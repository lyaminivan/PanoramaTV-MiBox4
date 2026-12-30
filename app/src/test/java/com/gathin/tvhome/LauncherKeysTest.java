package com.gathin.tvhome;

import android.content.*;
import android.content.pm.ApplicationInfo;
import android.os.*;
import android.view.KeyEvent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import java.util.*;
import static org.junit.Assert.*;
import static com.gathin.tvhome.PanoramaTest.key;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class LauncherKeysTest {
    private final List<String> calls=new ArrayList<>();
    private LauncherKeys keys(){
        return new LauncherKeys(RuntimeEnvironment.getApplication().getSharedPreferences("keys",0),
            new Handler(Looper.getMainLooper()),calls::add);
    }
    private void press(LauncherKeys keys,long t,int ms){
        assertTrue(keys.handle(new KeyEvent(t,t,0,189,0)));
        assertTrue(keys.handle(new KeyEvent(t,t+ms,1,189,0)));
    }
    @Test public void androidLongPressFlag(){
        LauncherKeys k=keys();
        k.handle(new KeyEvent(1,1,0,82,0,0,-1,0,0));
        k.handle(new KeyEvent(1,1,0,82,1,0,-1,0,KeyEvent.FLAG_LONG_PRESS));
        k.handle(new KeyEvent(1,1,1,82,0,0,-1,0,0));
        assertEquals(Collections.singletonList(LauncherKeys.RECENT),calls);
    }
    @Test public void gestures(){
        LauncherKeys k=keys();
        k.set("BUTTON_2",0,"one");k.set("BUTTON_2",1,"long");k.set("BUTTON_2",2,"two");
        press(k,1,50);assertTrue(calls.isEmpty());
        press(k,101,50);press(k,300,500);press(k,1000,20);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(310));
        assertEquals(Arrays.asList("two","long","one"),calls);
        press(k,1500,20);k.cancel();
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(310));
        assertEquals(3,calls.size());
        assertEquals("one",keys().get("BUTTON_2",0));
        k.set("BUTTON_2",0,null);assertNull(keys().get("BUTTON_2",0));
    }
    @Test public void reservedAndCancelled(){
        LauncherKeys k=keys();
        for(int code:new int[]{3,4,19,20,21,22,23,24,25,26,66,79,82,85,164,170,172,178,219,231,223,224,187}){
            KeyEvent e=new KeyEvent(1,1,0,code,0,0,0,393);
            assertNull(LauncherKeys.id(e));
            if(code!=82)assertFalse(k.handle(e));
        }
        k.set("BUTTON_2",0,"one");
        k.handle(new KeyEvent(1,1,0,189,0));
        k.handle(new KeyEvent(1,2,1,189,0,0,0,0,KeyEvent.FLAG_CANCELED));
        k.handle(new KeyEvent(1,3,1,189,0));assertTrue(calls.isEmpty());
    }
    @Test public void learnScrollSaveAndReset(){
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            PanoramaActivity a=ctrl.get();
            for(int i:new int[]{19,23,20,20,20,20,20,23,20})key(a,i);
            key(a,23);key(a,189);key(a,23);
            for(int i=0;i<9;i++)key(a,20);
            assertEquals(9,a.menuIndex);
            key(a,23);
            var p=a.getSharedPreferences("shortcuts",0);
            assertEquals(PanoramaTest.IDS[8],p.getString("bind.BUTTON_2.0",null));
            key(a,20);key(a,20);key(a,23);key(a,23);
            assertFalse(p.contains("bind.BUTTON_2.0"));
            a.onBackPressed();assertEquals(5,a.menuIndex);
        }
    }
    @Test public void selectedDetailsAndHistory() throws Exception {
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            PanoramaActivity a=ctrl.get();
            String pkg=PanoramaTest.IDS[0];
            UninstallTest.handler(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,"test.settings",true,pkg);
            assertTrue(a.userApp(pkg));assertFalse(a.userApp(a.getPackageName()));
            key(a,23);key(a,23);
            assertEquals(pkg,a.getSharedPreferences("shortcuts",0).getString("recent",""));
            a.dispatchKeyEvent(new KeyEvent(1,1,0,82,0,0,-1,0,0));a.dispatchKeyEvent(new KeyEvent(1,601,1,82,0));
            key(a,23);key(a,20);key(a,23);
            Intent it=Shadows.shadowOf(a).getNextStartedActivity();
            assertEquals(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,it.getAction());
            assertEquals("test.settings",it.getComponent().getPackageName());
            assertEquals("package:"+pkg,it.getDataString());
            var info=Shadows.shadowOf(a.getPackageManager()).getInternalMutablePackageInfo(pkg).applicationInfo;
            for(int flag:new int[]{ApplicationInfo.FLAG_SYSTEM,ApplicationInfo.FLAG_UPDATED_SYSTEM_APP,ApplicationInfo.FLAG_PERSISTENT}){
                info.flags=flag;assertFalse(a.userApp(pkg));
            }
        }
    }
}
