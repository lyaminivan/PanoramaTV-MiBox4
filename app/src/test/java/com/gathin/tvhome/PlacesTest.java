package com.gathin.tvhome;

import android.app.job.*;
import android.content.Context;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowStatFs;
import static org.junit.Assert.*;
import java.util.*;
import java.io.*;
import java.nio.file.Files;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@org.robolectric.annotation.Config(sdk=28)
public class PlacesTest {
    Context app;
    Places places;
    @Before public void setup(){
        app=RuntimeEnvironment.getApplication();
        places=new Places(app);places.dir.mkdirs();
    }
    @Test public void reserveUsesAvailableBlocksAndAccountsForNextImage(){
        int blocks=(128*Places.MB+Places.MAX+16*1024)/ShadowStatFs.BLOCK_SIZE;
        try{
            ShadowStatFs.registerStats(places.dir,blocks*3,blocks*2,blocks);
            assertTrue(places.hasRoomForPhoto());
            ShadowStatFs.registerStats(places.dir,blocks*3,blocks*2,blocks-1);
            assertFalse(places.hasRoomForPhoto());
        }finally{ShadowStatFs.unregisterStats(places.dir);}
    }
    @Test public void lowStorageLeavesOfflineAlbumIntact()throws Exception{
        File img=new File(places.dir,"1.jpg");
        Files.write(img.toPath(),new byte[]{1,2});
        Files.write(Places.note(img).toPath(),new byte[]{3});
        try{
            ShadowStatFs.registerStats(places.dir,100,50,1);
            assertFalse(places.refresh());
            assertEquals(Collections.singletonList(img),places.list());
            assertFalse(new File(places.dir,"image.part").exists());
        }finally{ShadowStatFs.unregisterStats(places.dir);}
    }
    @Test public void dailyNetworkOnly(){
        long day=PlacesJob.DAY;
        assertEquals(day,PlacesJob.delay(100,100));
        assertEquals(0,PlacesJob.delay(day+100,100));
        assertEquals(0,PlacesJob.delay(1,100));
        assertEquals(0,PlacesJob.delay(1,0));
        Saver s=new Saver(app);
        JobScheduler js=app.getSystemService(JobScheduler.class);
        s.change("placesOnline",9,1);
        PlacesJob.plan(app,s);
        assertEquals(JobInfo.NETWORK_TYPE_ANY,js.getPendingJob(PlacesJob.ID).getNetworkType());
        PlacesJob.plan(app,s);
        assertEquals(1,js.getAllPendingJobs().size());
        s.change("order",9,-1);PlacesJob.plan(app,s);
        assertNull(js.getPendingJob(PlacesJob.ID));
        s.change("placesOnline",9,1);
        assertFalse(s.online());
    }
    @Test public void extractionAndAttribution()throws Exception{
        JSONObject page=new JSONObject().put("title","Место (озеро)").put("pageid",55)
        .put("lastrevid",321).put("coordinates",new JSONArray().put(new JSONObject()))
        .put("extract","Ме́сто (англ. Test) — горное озеро на севере страны. Вторая фраза.")
        .put("pageimage","Lake_photo.jpg").put("original",new JSONObject().put("source","https://upload.wikimedia.org/commons/file").put("width",3000).put("height",2000));
        Map<String,String> countries=Collections.singletonMap("Место (озеро)","Страна");
        Map<String,JSONObject> cards=Places.articles(new JSONArray().put(page),countries);
        assertEquals("Горное озеро на севере страны.",cards.get("Lake_photo.jpg").getString("desc"));
        JSONObject meta=new JSONObject().put("Artist",new JSONObject().put("value","<b>Автор</b>"))
        .put("LicenseShortName",new JSONObject().put("value","CC BY-SA 4.0"));
        JSONObject image=new JSONObject().put("thumburl","https://thumb.wikimedia.org/file").put("thumbwidth",1920).put("thumbheight",1080).put("extmetadata",meta);
        JSONObject file=new JSONObject().put("title","File:Lake photo.jpg").put("imageinfo",new JSONArray().put(image));
        assertEquals("Автор",Places.photo(file,cards).getString("artist"));
        image.put("thumbheight",950);assertNull(Places.photo(file,cards));
        image.put("thumbheight",1080);meta.remove("LicenseShortName");assertNull(Places.photo(file,cards));
        page.remove("coordinates");assertTrue(Places.articles(new JSONArray().put(page),countries).isEmpty());
        assertEquals("",Places.lead("A sentence without any Russian words or accents."));
    }
    @Test public void rotationAndInterruptedDownload()throws Exception{
        for(int i=1;i<=28;i++){
            File f=new File(places.dir,i+".jpg");
            try(RandomAccessFile r=new RandomAccessFile(f,"rw")){r.setLength(300);}
            Files.write(Places.note(f).toPath(),new byte[]{1});
            assertTrue(f.setLastModified(i*10000L));
        }
        new File(places.dir,"image.part").createNewFile();
        places.trim();
        assertEquals(24,places.list().size());
        assertEquals("5.jpg",places.list().get(0).getName());
        assertFalse(new File(places.dir,"image.part").exists());
        for(File f:places.list()){
            long original=f.lastModified();
            try(RandomAccessFile r=new RandomAccessFile(f,"rw")){r.setLength(3*Places.MB);}
            assertTrue(f.setLastModified(original));
        }
        places.trim();
        assertTrue(places.list().size()<=14);
        assertEquals("28.jpg",places.list().get(places.list().size()-1).getName());
    }
    @Test public void publishAndRejectBroken()throws Exception{
        File part=new File(places.dir,"image.part");
        JSONObject card=new JSONObject().put("id",123).put("title","Озеро");
        try(InputStream in=app.getAssets().open("seasons/4-0.jpg")){Files.copy(in,part.toPath());}
        assertTrue(places.publish(part,card));
        Files.write(part.toPath(),new byte[]{1,2,3});
        assertFalse(places.publish(part,card));
        places.trim();
        assertEquals("Озеро",Places.read(places.list().get(0)).getString("title"));
    }
    @Test public void restrictSource()throws Exception{
        try{Places.fetch("https://example.org/file",new ByteArrayOutputStream(),100);fail();}
        catch(IOException expected){assertEquals("Unexpected source",expected.getMessage());}
    }
}
