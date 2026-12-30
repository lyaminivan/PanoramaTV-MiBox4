package com.gathin.tvhome;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class PanoramaTest {
 static final String[] IDS={"test.app00","test.app01","test.app02","test.app03","test.app04",
  "test.app05","test.app06","test.app07","test.app08","test.app09","test.app10"};
 @Test public void config() {
  Config c=Config.load(RuntimeEnvironment.getApplication());
  assertEquals("24",c.clockFormat);
  assertTrue(c.reducedMotion);
  assertEquals("",c.locale);
 }
 @Test public void remoteAndWallpaper() throws Exception {
   installBase();
   try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
    PanoramaActivity a=ctrl.get();
    assertEquals(0,a.selected);
    java.util.Set<Integer> ids=new java.util.HashSet<>();
    for(int n=0;n<12;n++){
      ids.add(PanoramaActivity.WALL[n]);
      try(var stream=a.getAssets().open("wall"+PanoramaActivity.WALL[n]+".jpg")){
          assertTrue(stream.read()>0);
      }
    }
    assertEquals(12,ids.size());
    key(a,21);assertEquals(5,a.selected);key(a,22);assertEquals(0,a.selected);
    key(a,22);key(a,20);assertTrue(a.expanded);assertEquals(7,a.selected);
    key(a,21);assertEquals(6,a.selected);key(a,19);assertFalse(a.expanded);assertEquals(0,a.selected);
    key(a,19);assertEquals(1,a.tool);key(a,21);assertEquals(0,a.tool);key(a,20);assertEquals(-1,a.tool);
    key(a,20);a.onBackPressed();assertFalse(a.expanded);
    key(a,82);assertTrue(a.inMenu());
    a.onBackPressed();
   }
 }
 static void key(PanoramaActivity a,int k){assertTrue(a.dispatchKeyEvent(new android.view.KeyEvent(0,k)));a.dispatchKeyEvent(new android.view.KeyEvent(1,k));}
 static void installBase(){for(String id:IDS)install(id);}
 static void install(String pkg){install(pkg,pkg,true);}
 private static void install(String pkg,String title,boolean television){
    var pm=org.robolectric.Shadows.shadowOf(RuntimeEnvironment.getApplication().getPackageManager());
    var c=new android.content.ComponentName(pkg,pkg+".Launch");
    var a=pm.addActivityIfNotPresent(c);a.exported=true;a.enabled=true;a.nonLocalizedLabel=title;
    var filter=new android.content.IntentFilter(android.content.Intent.ACTION_MAIN);
    filter.addCategory(android.content.Intent.CATEGORY_LAUNCHER);
    if(television)filter.addCategory(android.content.Intent.CATEGORY_LEANBACK_LAUNCHER);
    pm.addIntentFilterForActivity(c,filter);
 }
 @Test public void settingsWithoutAppsAndNoSiblingLauncher(){
    String base=BuildConfig.APPLICATION_ID.replaceFirst("[.]preview$","");
    install(base);install(base+".preview");install("com.android.tv.settings");install("com.android.settings");
    try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
        var a=ctrl.get();
        assertEquals(java.util.Collections.singletonList("@settings"),a.order);
        assertEquals(a.getString(R.string.pano_settings),a.label(a.order.get(0)));
        assertEquals(1,visible(a));
    }
 }
 @Test public void initialOrderUsesTvLabelsThenPackagesAndKeepsSavedPositions(){
    install("test.phone","AAA",false);
    install("test.d","Beta",true);install("test.a","Beta",true);install("test.c","Alpha",true);
    try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
        var a=ctrl.get();
        assertEquals(java.util.Arrays.asList("test.c","test.a","test.d","test.phone","@settings"),a.order);
        assertEquals("Alpha",a.label("test.c"));
        a.exchange("test.c","test.phone");
        a.pick(3); key(a,82);key(a,23);
        assertEquals(PanoramaActivity.WALL[0],a.preview);
        a.onBackPressed();a.onBackPressed();
        install("test.new","AAA",true);
        ctrl.recreate();
        assertEquals(java.util.Arrays.asList("test.phone","test.a","test.d","test.c","@settings","test.new"),ctrl.get().order);
    }
 }
 @Test public void dynamic() {
    installBase();
    try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
        PanoramaActivity a=ctrl.get();assertEquals(12,a.order.size());
        install("test.movie");install("test.radio");
        ctrl.pause().resume();
        assertEquals(14,a.order.size());
        key(a,20);key(a,20);assertEquals(12,a.selected);
        key(a,21);assertEquals(13,a.selected);
        key(a,22);assertEquals(12,a.selected);
        String extra=a.order.get(12);
        a.exchange(extra,IDS[0]);
        assertEquals(extra,a.order.get(0));
        ctrl.recreate();a=ctrl.get();assertEquals(extra,a.order.get(0));
        var pm=org.robolectric.Shadows.shadowOf(a.getPackageManager());pm.removeActivity(new android.content.ComponentName(extra,extra+".Launch"));pm.deletePackage(extra);
        ctrl.pause().resume();assertEquals(13,a.order.size());assertFalse(a.order.contains(extra));
    }
 }
 @Test public void holdOpensEditor(){
    installBase();
    try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
      var a=ctrl.get();
      a.dispatchKeyEvent(new android.view.KeyEvent(0,23));
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(600,java.util.concurrent.TimeUnit.MILLISECONDS);
      a.dispatchKeyEvent(new android.view.KeyEvent(1,23));
      assertTrue(a.inMenu());assertEquals(PanoramaActivity.Page.EDIT,a.page);
      a.onBackPressed();
   }
 }
 @Test public void packageArrivalAndLaunch(){
   installBase();
   try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
     var a=ctrl.get(); install("org.test.plus");
     a.sendBroadcast(new android.content.Intent(android.content.Intent.ACTION_PACKAGE_ADDED,android.net.Uri.parse("package:org.test.plus")));
     org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(800,java.util.concurrent.TimeUnit.MILLISECONDS);
     assertEquals("org.test.plus",a.order.get(a.order.size()-1));
     a.pick(a.order.size()-1);
     a.dispatchKeyEvent(new android.view.KeyEvent(0,23));a.dispatchKeyEvent(new android.view.KeyEvent(1,23));
     assertEquals("org.test.plus",org.robolectric.Shadows.shadowOf(a).getNextStartedActivity().getComponent().getPackageName());
   }
 }
 @Test public void threeRowsAndScroll(){
    installBase();
    for(int i=0;i<16;i++)install("test.extra"+i);
    try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
      var a=ctrl.get();
      var clock=org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper());
      for(int i=1;i<=4;i++){
        key(a,20);clock.idleFor(400,java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals(i*6,a.selected);assertEquals(i,a.rowPosition,.001f);
        assertEquals(Math.min(18,6*(i+1))-(i==4?2:0),visible(a));
      }
      key(a,19);key(a,19);clock.idleFor(400,java.util.concurrent.TimeUnit.MILLISECONDS);
      assertEquals(2,a.rowPosition,.001f);assertEquals(18,visible(a));
      a.onBackPressed();clock.idleFor(400,java.util.concurrent.TimeUnit.MILLISECONDS);
      assertEquals(0,a.rowPosition,.001f);assertEquals(6,visible(a));
    }
 }
 private int visible(PanoramaActivity a){
   android.view.ViewGroup root=(android.view.ViewGroup)((android.view.ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);
   int count=0;
   for(int j=0;j<root.getChildCount();j++)if(root.getChildAt(j) instanceof android.widget.FrameLayout){
      android.view.ViewGroup dock=(android.view.ViewGroup)root.getChildAt(j);
      for(int k=2;k<dock.getChildCount();k++)if(dock.getChildAt(k) instanceof android.widget.ImageView && dock.getChildAt(k).isShown())count++;
   }
   return count;
 }

 @Test public void controlCenterAndFilmstrip(){
   installBase();
   try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
     var a=ctrl.get();
     var prefs=a.getSharedPreferences("backgrounds",0);
     String id=a.order.get(0);
     key(a,19);key(a,23);assertTrue(a.inMenu());
     assertEquals(8,a.countRows);key(a,20);assertEquals(1,a.menuIndex);
     a.onBackPressed();icons(a);key(a,82);key(a,23);
     assertTrue(a.gallery());assertEquals(3,a.preview);
     for(int i=0;i<15;i++)key(a,22);
     assertEquals(11,a.preview);assertFalse(prefs.contains(id));
     a.onBackPressed();assertTrue(a.inMenu());key(a,23);assertEquals(3,a.preview);
     key(a,21);key(a,23);assertEquals(2,prefs.getInt(id,-1));
     assertFalse(a.inMenu());assertFalse(a.gallery());assertEquals(-1,a.tool);
     key(a,22);key(a,82);key(a,23);
     assertEquals(6,a.preview);a.onBackPressed();a.onBackPressed();
     key(a,21);key(a,82);key(a,23);assertEquals(2,a.preview);
     key(a,20);key(a,23);assertFalse(prefs.contains(id));
   }
 }
 @Test public void galleryFromTile(){
   installBase();
   try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
     var a=ctrl.get();a.pick(7);key(a,82);
     key(a,23);assertTrue(a.gallery());key(a,22);a.onBackPressed();
     assertTrue(a.inMenu());a.onBackPressed();icons(a);
     assertFalse(a.inMenu());assertEquals(7,a.selected);
     key(a,82);key(a,23);key(a,22);key(a,23);
     assertEquals(8,a.getSharedPreferences("backgrounds",0).getInt(a.order.get(7),-1));
     icons(a);
   }
 }
 private void icons(PanoramaActivity a){
   android.view.ViewGroup root=(android.view.ViewGroup)((android.view.ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);
   int checked=0;
   for(int i=0;i<root.getChildCount();i++){
     var child=root.getChildAt(i);
     if(child instanceof android.widget.ImageView&&child.getContentDescription()!=null){
       var image=(android.widget.ImageView)child;
       assertEquals(255,image.getImageAlpha());assertTrue(image.getAlpha()>0f);
       assertNotNull(image.getDrawable());checked++;
     }
   }
   assertEquals(2,checked);
 }
 @Test public void ninthRowAndCustomIcon(){
   installBase();for(int i=0;i<38;i++)install("tv.extra"+i);
   try(var ctrl=org.robolectric.Robolectric.buildActivity(PanoramaActivity.class).setup()){
     var a=ctrl.get();var clock=org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper());
     assertEquals(50,a.order.size());a.pick(5);
     for(int row=1;row<=8;row++){
        key(a,20);clock.idleFor(400,java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals(Math.min(49,row*6+5),a.selected);
        assertEquals(row,a.rowPosition,.001f);
        assertEquals(row==8?14:row==1?12:18,visible(a));
     }
     key(a,20);assertEquals(49,a.selected);String last=a.order.get(49);
     key(a,82);key(a,20);key(a,23);key(a,20);key(a,20);key(a,23);
     assertEquals(2,a.getSharedPreferences("layout",0).getInt("style."+last,-1));
     key(a,82);key(a,20);key(a,20);key(a,23);
     assertEquals(49,a.countRows);
     for(int j=0;j<48;j++)key(a,20);
     assertEquals(48,a.menuIndex);a.onBackPressed();assertEquals(2,a.menuIndex);
     key(a,20);key(a,23);assertEquals(6,a.countRows);key(a,23);
     assertEquals(last,a.order.get(0));assertEquals(0,a.selected);icons(a);
     ctrl.recreate();a=ctrl.get();assertEquals(last,a.order.get(0));
     assertEquals(2,a.getSharedPreferences("layout",0).getInt("style."+last,-1));
   }
 }
}
