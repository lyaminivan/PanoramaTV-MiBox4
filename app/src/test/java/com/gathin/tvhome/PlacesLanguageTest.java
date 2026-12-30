package com.gathin.tvhome;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28)
public class PlacesLanguageTest {
    @Test public void englishUsesEnglishSourceAndLead()throws Exception{
        Context app=RuntimeEnvironment.getApplication();
        Places en=new Places(app,true),ru=new Places(app,false);
        assertTrue(en.categories().contains("Iceland|Waterfalls of Iceland"));
        assertTrue(ru.categories().contains("Исландия|Водопады Исландии"));
        assertEquals(24,en.categories().size());
        for(String line:en.categories())assertTrue(line.matches("[A-Za-z ]+[|][A-Za-z ]+"));
        JSONObject original=new JSONObject().put("source","https://upload.wikimedia.org/wikipedia/commons/photo.jpg")
            .put("width",3000).put("height",2000);
        JSONObject page=new JSONObject().put("title","Gullfoss").put("pageid",7).put("lastrevid",123)
            .put("coordinates",new JSONArray().put(new JSONObject())).put("pageimage","Falls.jpg")
            .put("original",original).put("extract","Gullfoss (Golden Falls) is a waterfall in the south of Iceland.[1] Another sentence.");
        JSONArray pages=new JSONArray().put(page);
        Map<String,String> countries=Collections.singletonMap("Gullfoss","Iceland");
        JSONObject card=Places.articles(pages,countries,true).get("Falls.jpg");
        assertEquals("Gullfoss is a waterfall in the south of Iceland.",card.getString("desc"));
        assertEquals("https://en.wikipedia.org/w/index.php?oldid=123",card.getString("wiki"));
        assertEquals("Iceland",card.getString("country"));
        assertTrue(Places.articles(pages,countries,false).isEmpty());
        assertTrue(Places.articles(pages,Collections.singletonMap("Gullfoss","Исландия"),true).isEmpty());
        original.put("source","https://example.org/commons/photo.jpg");
        assertTrue(Places.articles(pages,countries,true).isEmpty());
        original.put("source","https://upload.wikimedia.org/wikipedia/commons/photo.jpg");
        page.put("extract","Гюдльфосс — водопад на юге Исландии, на реке Хвитау.");
        assertTrue(Places.articles(pages,countries,true).isEmpty());
    }

    @Test public void onlyCommonsImageHostsAreAccepted()throws Exception{
        JSONObject meta=new JSONObject().put("Artist",new JSONObject().put("value","Author"))
            .put("LicenseShortName",new JSONObject().put("value","CC BY-SA 4.0"));
        JSONObject image=new JSONObject().put("thumbwidth",1920).put("thumbheight",1080).put("extmetadata",meta);
        JSONObject page=new JSONObject().put("title","File:Lake.jpg").put("imageinfo",new JSONArray().put(image));
        Map<String,JSONObject> cards=Collections.singletonMap("Lake.jpg",new JSONObject());
        for(String bad:new String[]{"http://upload.wikimedia.org/x","https://upload.wikimedia.org.example.org/x",
                "https://user@thumb.wikimedia.org/x","https://upload.wikimedia.org:8443/x","https://en.wikipedia.org/x"}){
            image.put("thumburl",bad);
            assertNull(Places.photo(page,cards));
        }
        image.put("thumburl","https://upload.wikimedia.org/wikipedia/commons/thumb/file.jpg");
        assertNotNull(Places.photo(page,cards));
        meta.put("LicenseShortName",new JSONObject().put("value","CC BY-NC 4.0"));
        assertNull(Places.photo(page,cards));
    }

    private static File cached(Places album,int id,String title,long age,int size)throws Exception{
        album.dir.mkdirs();
        File jpeg=new File(album.dir,id+".jpg");
        try(RandomAccessFile r=new RandomAccessFile(jpeg,"rw")){r.setLength(size);}
        Files.write(Places.note(jpeg).toPath(),new JSONObject().put("title",title).toString().getBytes(UTF_8));
        assertTrue(jpeg.setLastModified(age*10000));
        return jpeg;
    }

    @Test public void samePageIdIsIsolatedAndBothLanguagesShareLimits()throws Exception{
        Context app=RuntimeEnvironment.getApplication();
        LauncherLocale.select(app,"ru");
        Places ru=new Places(app);
        LauncherLocale.select(app,"en");
        Places en=new Places(app);
        assertEquals(new File(app.getCacheDir(),"places-v1"),ru.dir);
        File oldest=cached(ru,1,"Озеро",1,100);
        cached(en,1,"Lake",2,100);
        assertEquals("Озеро",Places.read(ru.list().get(0)).getString("title"));
        assertEquals("Lake",Places.read(en.list().get(0)).getString("title"));
        LauncherLocale.select(app,"ru");
        assertEquals(oldest,new Places(app).list().get(0));
        for(int i=2;i<=13;i++){
            cached(ru,i,"Озеро",2L*i-1,100);
            cached(en,i,"Lake",2L*i,100);
        }
        en.trim();
        assertFalse(oldest.exists());
        assertEquals(12,ru.list().size());
        assertEquals(12,en.list().size());
        for(int i=2;i<=13;i++){
            cached(ru,i,"Озеро",2L*i-1,3*Places.MB);
            cached(en,i,"Lake",2L*i,3*Places.MB);
        }
        ru.trim();
        assertEquals(14,ru.list().size()+en.list().size());
        long bytes=0;
        for(Places album:new Places[]{ru,en})for(File f:album.list())bytes+=f.length()+Places.note(f).length();
        assertTrue(bytes<=Places.CAP-Places.MAX-16384);
    }

    @Test public void schedulerReplacesOnlyStaleLanguageAndKeepsOptIn() {
        Context app=RuntimeEnvironment.getApplication();
        Saver saver=new Saver(app);
        JobScheduler js=app.getSystemService(JobScheduler.class);
        assertFalse(saver.online());
        PlacesJob.enqueue(app,saver,true);
        assertTrue(js.getAllPendingJobs().isEmpty());
        saver.change("placesOnline",Saver.PLACES,1);
        assertEquals("places.last",PlacesJob.lastKey(false));
        assertNotEquals(PlacesJob.lastKey(true),PlacesJob.lastKey(false));
        js.schedule(new JobInfo.Builder(PlacesJob.ID,new ComponentName(app,PlacesJob.class))
            .setMinimumLatency(PlacesJob.DAY).build());
        PlacesJob.enqueue(app,saver,false);
        assertEquals(PlacesJob.DAY,js.getPendingJob(PlacesJob.ID).getMinLatencyMillis());
        PlacesJob.enqueue(app,saver,true);
        PlacesJob.enqueue(app,saver,true);
        assertNull(js.getPendingJob(PlacesJob.ID));
        assertEquals(1,js.getAllPendingJobs().size());
        JobInfo english=js.getPendingJob(PlacesJob.ID+1);
        assertTrue(english.getExtras().getBoolean(PlacesJob.ENGLISH));
        assertEquals(JobInfo.NETWORK_TYPE_ANY,english.getNetworkType());
        PlacesJob.enqueue(app,saver,false);
        assertNull(js.getPendingJob(PlacesJob.ID+1));
        assertFalse(js.getPendingJob(PlacesJob.ID).getExtras().getBoolean(PlacesJob.ENGLISH));
        saver.change("placesOnline",Saver.PLACES,1);
        PlacesJob.enqueue(app,saver,true);
        assertTrue(js.getAllPendingJobs().isEmpty());
    }
}
