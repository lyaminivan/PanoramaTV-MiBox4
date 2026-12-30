package com.gathin.tvhome;

import android.graphics.*;
import android.view.*;
import java.io.*;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@org.robolectric.annotation.Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class PanoramaRenderTest {
 @Test public void draw() throws Exception{
  PanoramaTest.installBase();PanoramaTest.install("test.store");PanoramaTest.install("test.tv");
  try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
   var a=c.get();
   View root=a.findViewById(android.R.id.content);
   var clock=Shadows.shadowOf(android.os.Looper.getMainLooper());
   for(int n=0;n<12;n++){
    if(n>0&&n<3)a.pick(n*6);
    if(n==3){a.pick(0);PanoramaTest.key(a,19);PanoramaTest.key(a,23);}
    if(n==4){a.onBackPressed();a.pick(7);PanoramaTest.key(a,82);}
    if(n==5){PanoramaTest.key(a,20);PanoramaTest.key(a,23);}
    if(n==6){a.onBackPressed();PanoramaTest.key(a,19);PanoramaTest.key(a,23);for(int k=0;k<18;k++){Thread.sleep(45);clock.idle();}}
    if(n==7){a.onBackPressed();a.onBackPressed();}
    if(n==8){
     a.onNewIntent(new android.content.Intent());
     for(int k:new int[]{19,23,20,20,20,20,20,23})PanoramaTest.key(a,k);
    }
    if(n==9){PanoramaTest.key(a,23);PanoramaTest.key(a,20);}
    if(n==10||n==11)PanoramaTest.key(a,23);
    if(n==11)assertEquals(PanoramaTest.IDS[0],NetflixLinkActivity.target(a));
    Thread.sleep(500);
    clock.idleFor(1000,TimeUnit.MILLISECONDS);
    root.measure(View.MeasureSpec.makeMeasureSpec(1920,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY));root.layout(0,0,1920,1080);
    Bitmap b=Bitmap.createBitmap(1920,1080,Bitmap.Config.ARGB_8888);
    root.draw(new Canvas(b));
    String dir="build/screens/"+a.getPackageName();new File(dir).mkdirs();
    try(OutputStream o=new FileOutputStream(dir+"/home"+n+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
    assertNotEquals(b.getPixel(130,450),b.getPixel(1300,450));
   }
  }
 }
}
