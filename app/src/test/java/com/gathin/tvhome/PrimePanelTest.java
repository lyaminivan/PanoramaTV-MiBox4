package com.gathin.tvhome;

import android.app.Service;
import android.content.ComponentName;
import android.view.View;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import static com.gathin.tvhome.PanoramaTest.key;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28,qualifiers="ru-w960dp-h540dp-land-television-xhdpi")
public class PrimePanelTest {
    @Before public void setup(){PrimePlatformTest.miBox();}

    private static void assertPanelText(PanoramaActivity a,String text){
        var matches=new ArrayList<View>();
        a.findViewById(android.R.id.content).findViewsWithText(matches,text,View.FIND_VIEWS_WITH_TEXT);
        assertFalse("Expected visible text: "+text,matches.isEmpty());
    }

    @Test
    @org.robolectric.annotation.Config(qualifiers="en-w960dp-h540dp-land-television-xhdpi")
    public void englishPermissionNoticeBeforeChoosingAnAction(){
        PanoramaTest.installBase();
        var app=RuntimeEnvironment.getApplication();
        Shadows.shadowOf(app).denyPermissions("android.permission.READ_LOGS");
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            a.buttons();
            key(a,20);key(a,23);
            assertPanelText(a,"Choose action");
            assertPanelText(a,"READ_LOGS");
            assertPanelText(a,"Separate permission needed");
            assertNull(PrimeFeature.target(a));
            assertFalse(PrimeFeature.allowed(a));
            assertFalse(PrimeFeature.enabled(a));
            assertNull(Shadows.shadowOf(app).getNextStartedService());
        }
    }

    @Test public void chooseWithoutPermissionAndReset() throws Exception {
        PanoramaTest.installBase();
        var app=RuntimeEnvironment.getApplication();
        Shadows.shadowOf(app).denyPermissions("android.permission.READ_LOGS");
        assertFalse(PrimeFeature.allowed(app));
        assertFalse(app.getPackageManager().getServiceInfo(new ComponentName(app,PrimeService.class),0).exported);
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            assertNull(PrimeFeature.target(a));
            NetflixLinkActivity.assign(a,PanoramaTest.IDS[1]);
            for(int i:new int[]{19,23,20,20,20,20,20,23,20,23})key(a,i);
            assertPanelText(a,"READ_LOGS");
            assertPanelText(a,"Нужно отдельное разрешение");
            for(int i:new int[]{23,20,23})key(a,i);
            assertEquals(PanoramaTest.IDS[0],PrimeFeature.target(a));
            key(a,20);key(a,23);
            assertFalse(PrimeFeature.enabled(a));
            assertFalse(PrimeService.active);
            assertNull(Shadows.shadowOf(app).getNextStartedService());
            key(a,20);key(a,23);
            assertNull(PrimeFeature.target(a));
            assertEquals(PanoramaTest.IDS[1],NetflixLinkActivity.target(a));
        }
    }
    @Test public void confirmBeforeService(){
        PanoramaTest.installBase();
        var app=RuntimeEnvironment.getApplication();
        Shadows.shadowOf(app).grantPermissions("android.permission.READ_LOGS");
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            for(int i:new int[]{19,23,20,20,20,20,20,23,20,23,23,23,20,23})key(a,i);
            assertEquals(LauncherKeys.RECENT,PrimeFeature.target(a));
            assertNull(Shadows.shadowOf(app).getNextStartedService());
            assertFalse(PrimeFeature.enabled(a));
            assertPanelText(a,"READ_LOGS");
            key(a,23);
            assertFalse(PrimeFeature.enabled(a));
            assertNull(Shadows.shadowOf(app).getNextStartedService());
            for(int i:new int[]{20,23,20,20,23})key(a,i);
            assertTrue(PrimeFeature.enabled(a));
            assertTrue(PrimeFeature.autostart(a));
            assertEquals(new ComponentName(a,PrimeService.class),Shadows.shadowOf(app).getNextStartedService().getComponent());
        }
    }
    @Test public void noReaderWithoutPermission(){
        var app=RuntimeEnvironment.getApplication();
        Shadows.shadowOf(app).denyPermissions("android.permission.READ_LOGS");
        app.getSharedPreferences("shortcuts",0).edit().putString("primeTarget",LauncherKeys.RECENT).apply();
        PrimeFeature.persist(app,true);
        assertFalse(PrimeFeature.ready(app));
        var ctrl=Robolectric.buildService(PrimeRecoveryTest.TestService.class).create();
        try{
            assertEquals(Service.START_NOT_STICKY,ctrl.get().onStartCommand(null,0,1));
            assertFalse(PrimeService.active);
            assertEquals(0,ctrl.get().opened);
            assertTrue(Shadows.shadowOf(ctrl.get()).isStoppedBySelf());
        }finally{ctrl.destroy();}
    }
}
