package com.gathin.tvhome;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.os.*;
import java.io.*;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;
import static com.gathin.tvhome.PanoramaTest.key;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@org.robolectric.annotation.Config(sdk=28,qualifiers="ru-w960dp-h540dp-land-television-xhdpi")
public class SaverTest {
    private void idle(long ms){Shadows.shadowOf(Looper.getMainLooper()).idleFor(ms,TimeUnit.MILLISECONDS);}
    private boolean hasText(View view,String expected){
        if(view instanceof android.widget.TextView t)return expected.contentEquals(t.getText());
        if(view instanceof ViewGroup group)
            for(int i=0;i<group.getChildCount();i++)if(hasText(group.getChildAt(i),expected))return true;
        return false;
    }
    @Test public void russianGalleryAndEnglishOverrideKeepTheSameChoices(){
        var app=RuntimeEnvironment.getApplication();
        var russian=new Saver(app);
        assertEquals("Места",russian.title(russian.selected()));
        assertEquals("3 мин",russian.delay());
        assertEquals("Канада",russian.region(40));
        assertEquals("Марина-Бэй",russian.name(42));
        assertEquals("Мельбурн",russian.name(44));
        assertEquals("Буффало",russian.name(46));
        try(var ctrl=Robolectric.buildActivity(SeasonGallery.class).setup()){
            var a=ctrl.get();
            assertTrue(hasText(a.findViewById(android.R.id.content),"14 фотографий · Слайд-шоу"));
        }
        russian.select(Saver.POND);russian.changeDelay(1);
        var saved=russian.prefs.getAll();
        LauncherLocale.select(app,"en");
        try(var ctrl=Robolectric.buildActivity(SeasonGallery.class).setup()){
            var a=ctrl.get();
            assertEquals(Saver.POND,a.index);
            assertEquals("5 min",a.saver.delay());
            assertTrue(hasText(a.findViewById(android.R.id.content),"Koi pond"));
            assertTrue(hasText(a.findViewById(android.R.id.content),"Ripples and koi"));
            assertEquals(saved,a.saver.prefs.getAll());
        }finally{LauncherLocale.select(app,"");}
    }
    @Test
    @org.robolectric.annotation.Config(qualifiers="en-w960dp-h540dp-land-television-xhdpi")
    public void englishGalleryAndLocalAlbums(){
        var app=RuntimeEnvironment.getApplication();
        var saver=new Saver(app);
        assertEquals("Places",saver.title(saver.selected()));
        assertEquals("3 min",saver.delay());
        assertEquals("Kuang Si Falls",saver.name(11));
        assertEquals("Singapore",saver.region(42));
        assertEquals("Melbourne",saver.name(44));
        assertEquals("USA",saver.region(46));
        for(int scene:Saver.GRID){
            assertFalse(saver.title(scene).isEmpty());
            if(Saver.photos(scene))for(int id:Saver.album(scene)){
                assertFalse(saver.name(id).matches(".*[А-Яа-яЁё].*"));
                assertFalse(saver.region(id).matches(".*[А-Яа-яЁё].*"));
            }
        }
        try(var ctrl=Robolectric.buildActivity(SeasonGallery.class).setup()){
            var a=ctrl.get();
            var root=a.findViewById(android.R.id.content);
            assertTrue(hasText(root,"14 photos · Slideshow"));
            press(a,22,22);
            assertTrue(hasText(root,"3 photos · Slideshow"));
            press(a,20,20,22);
            assertTrue(hasText(root,"Ripples and koi"));
        }
        saver.prefs.edit().putInt("delay",7).apply();
        assertEquals("Never",saver.delay());
    }
    @Test public void timer(){
        PanoramaTest.installBase();
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();c.windowFocusChanged(true);
            assertEquals(3,a.saver.minutes());assertEquals(30,a.saver.seconds(9));assertEquals(Saver.PLACES,a.saver.selected());
            idle(179000);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            key(a,22);idle(179000);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            idle(1100);assertEquals(ClockActivity.class.getName(),Shadows.shadowOf(a).getNextStartedActivity().getComponent().getClassName());
            a.restartIdleClock();c.pause();idle(181000);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            a.saver.prefs.edit().putInt("delay",7).apply();c.resume();idle(181000);
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
        }
    }
    @Test public void rotation(){
        var s=new Saver(RuntimeEnvironment.getApplication());
        assertFalse(s.auto());assertFalse(s.online());
        for(int n:new int[]{0,1,2,3,4,9}){
            var deck=new PhotoDeck(n);
            File last=null;
            for(int round=0;round<10;round++){
                var seen=new java.util.HashSet<File>();
                for(int i=0;i<deck.local.size();i++){
                    File f=deck.next(0,0,java.util.Collections.emptyList());
                    assertNotEquals(last,f);assertTrue(seen.add(f));last=f;
                    if(round==0&&i==0)assertEquals(deck.local.get(0),f);
                    if(n==4)assertFalse(f.getName().matches("4-[24].jpg"));
                }
            }
        }
        String[] days={"01-01","01-14","01-15","02-29","03-01","05-31","06-01","08-31","09-01","11-30","12-01","12-14","12-15","12-31"};
        int[] expected={4,4,3,3,0,0,1,1,2,2,3,3,4,4};
        for(int j=0;j<days.length;j++)assertEquals(expected[j],Saver.season(java.time.LocalDate.parse("2028-"+days[j])));
        s.select(6);assertFalse(s.auto());assertEquals(6,s.current());s.select(Saver.CALENDAR);assertTrue(s.auto());s.select(6);assertEquals(6,s.current());
    }
    @Test public void gallery()throws Exception{
        PanoramaTest.installBase();
        try(var c=Robolectric.buildActivity(SeasonGallery.class).setup()){
            var a=c.get();
            for(int n:Saver.GRID){assertEquals(n,a.index);press(a,22);}
            shot(a,"gallery");
            press(a,20,20,20,22,23);
            assertEquals(Saver.POND,a.index);
            assertEquals(0,a.row);
            press(a,20,20);
            assertEquals(0,a.row); // Preview and default are the only actions on live scenes.
            press(a,23);
            assertEquals(Saver.POND,Shadows.shadowOf(a).getNextStartedActivity().getIntExtra("preview",-1));
            assertEquals(9,a.saver.selected());
            press(a,20,23);assertFalse(a.isFinishing());assertEquals(Saver.POND,a.saver.selected());
            a.onBackPressed();press(a,19,19,19,23,20,23);
            assertTrue(a.saver.auto());assertFalse(a.isFinishing());
        }
    }
    @Test public void verticalWrapPreservesBothColumns(){
        try(var ctrl=Robolectric.buildActivity(SeasonGallery.class).setup()){
            var gallery=ctrl.get();
            press(gallery,19);assertEquals(Saver.ORRERY,gallery.index);
            press(gallery,20);assertEquals(Saver.PLACES,gallery.index);
            press(gallery,22,19);assertEquals(Saver.CABIN,gallery.index);
            press(gallery,20);assertEquals(Saver.CALENDAR,gallery.index);
        }
    }
    private void press(SeasonGallery a,int... keys){
        for(int k:keys)a.onKeyDown(k,new KeyEvent(0,k));
    }
    @Test public void separateSettings(){
        var a=new Saver(RuntimeEnvironment.getApplication());
        a.change("order",4,-1);a.change("pick",4,1);a.change("motion",4,1);
        a.change("caption",4,1);a.change("duration",2,1);
        assertEquals(2,a.order(4));assertEquals(1,a.photo(4));assertFalse(a.captions(4));
        assertTrue(a.captions(0));assertEquals(0,a.order(0));assertTrue(a.motion(0));
        assertEquals(60,a.seconds(2));assertEquals(30,a.seconds(0));
        var deck=new PhotoDeck(4);
        assertEquals("4-1.jpg",deck.next(2,1,java.util.Collections.emptyList()).getName());
    }
    @Test public void upgrade(){
        var ctx=RuntimeEnvironment.getApplication();
        ctx.getSharedPreferences("panorama.saver",0).edit().clear().putBoolean("calendar",false)
            .putInt("scene",1).putInt("order",2).apply();
        var s=new Saver(ctx);assertEquals(1,s.selected());
        assertEquals(0,s.order(0));
    }
    @Test public void places()throws Exception{
        new Saver(RuntimeEnvironment.getApplication()).change("order",9,-1);
        try(var c=Robolectric.buildActivity(ClockActivity.class).setup()){
            var a=c.get();assertNotNull(a.slides);
            for(int n=0;n<60&&a.slides.shown<0;n++){Thread.sleep(35);idle(10);}
            assertEquals(0,a.slides.shown);shot(a,"places");
        }
    }
    @Test public void renderEnglishOnRussianTv() throws Exception{
        var app=RuntimeEnvironment.getApplication();
        LauncherLocale.select(app,"en");
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            shot(a,"en-home");
            key(a,19);key(a,23);
            assertTrue(hasText(a.findViewById(android.R.id.content),"Language"));
            shot(a,"en-center");
            for(int i=0;i<7;i++)key(a,20);
            key(a,23);
            assertEquals(2,a.menuIndex);
            shot(a,"en-language");
            a.onBackPressed();
            assertEquals(7,a.menuIndex);
        }
        try(var ctrl=Robolectric.buildActivity(SeasonGallery.class).setup()){
            var a=ctrl.get();
            assertTrue(hasText(a.findViewById(android.R.id.content),"Places"));
            shot(a,"en-gallery");
        }
    }
    @Test public void menu() throws Exception{
        PanoramaTest.installBase();
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();
            key(a,19);key(a,23);shot(a,"center");
            key(a,20);key(a,23);shot(a,"remotes");key(a,23);
            assertTrue(Shadows.shadowOf(a).getNextStartedActivity().getComponent().getClassName().endsWith(".AddAccessoryActivity"));
            a.onBackPressed();key(a,20);key(a,20);key(a,23);
            assertEquals(PanoramaActivity.Page.SAVER,a.page);shot(a,"settings");
            assertEquals(3,a.countRows);
            key(a,23);assertEquals(SeasonGallery.class.getName(),Shadows.shadowOf(a).getNextStartedActivity().getComponent().getClassName());
            key(a,20);key(a,21);assertEquals(2,a.saver.minutes());key(a,22);key(a,22);assertEquals(5,a.saver.minutes());
            key(a,20);key(a,23);
            assertEquals(ClockActivity.class.getName(),Shadows.shadowOf(a).getNextStartedActivity().getComponent().getClassName());
            a.onBackPressed();assertEquals(3,a.menuIndex);
        }
    }
    @Test public void renderStyles() throws Exception{
        var s=new Saver(RuntimeEnvironment.getApplication());
        for(int i:Saver.GRID){
            if(i==Saver.CALENDAR||i==Saver.PLACES)continue;
            s.select(i);s.prefs.edit().putInt("order."+i,2).apply();
            try(var c=Robolectric.buildActivity(ClockActivity.class).setup()){
                var a=c.get();assertNotNull(a.renderer);
                if(i<5){
                    for(int n=0;n<50&&a.slides.shown<0;n++){Thread.sleep(40);idle(10);}
                    assertEquals(0,a.slides.shown);
                }else assertNull(a.slides);
                if(i==Saver.ORRERY)idle(5100);if(i!=Saver.POND)shot(a,"scene"+i);
                a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,23));assertFalse(a.isFinishing());a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,23));a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,23));assertTrue(a.isFinishing());
            }
        }
    }
    @Test public void timedPhotos() throws Exception{
        var s=new Saver(RuntimeEnvironment.getApplication());
        s.select(0);s.prefs.edit().putInt("order",1).putInt("duration",0).putInt("motion",0).apply();
        var slides=new PanoramaSlides(RuntimeEnvironment.getApplication(),s,0);
        try{
            slides.start();
            for(int i=0;i<2;i++){
                for(int n=0;n<60&&slides.shown!=i;n++){Thread.sleep(35);idle(10);}
                assertEquals(i,slides.shown);
                idle(14900);assertEquals(i,slides.shown);idle(150);
            }
        }finally{slides.stop();}
    }
    private void shot(Activity a,String name)throws Exception{
        var root=a.<View>findViewById(android.R.id.content);
        Thread.sleep(240);idle(1900);
        root.measure(View.MeasureSpec.makeMeasureSpec(1920,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY));root.layout(0,0,1920,1080);
        Bitmap b=Bitmap.createBitmap(1920,1080,Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(b));
        String dir="build/screens/"+a.getPackageName();new File(dir).mkdirs();
        try(OutputStream o=new FileOutputStream(dir+"/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    }
}
