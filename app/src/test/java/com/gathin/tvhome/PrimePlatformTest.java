package com.gathin.tvhome;

import android.content.Intent;
import android.os.Build;
import android.view.View;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowBuild;
import org.robolectric.util.ReflectionHelpers;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class PrimePlatformTest {
    static void miBox(){
        ShadowBuild.setModel("MIBOX4");
        ShadowBuild.setDevice("oneday");
        ReflectionHelpers.setStaticField(Build.class,"DISPLAY","PI.3933 release-keys");
    }
    @Before public void setup(){miBox();}

    @Test public void pieIsOptInEvenWhenPermissionIsAlreadyGranted(){
        var app=RuntimeEnvironment.getApplication();
        assertTrue(app.getResources().getBoolean(R.bool.prime_supported));
        Shadows.shadowOf(app).grantPermissions("android.permission.READ_LOGS");
        assertTrue(PrimeFeature.allowed(app));
        assertNull(PrimeFeature.target(app));
        assertFalse(PrimeFeature.enabled(app));
        assertFalse(PrimeFeature.ready(app));
        new PrimeBootReceiver().onReceive(app,new Intent(Intent.ACTION_BOOT_COMPLETED));
        assertNull(Shadows.shadowOf(app).getNextStartedService());
    }
    private static void noRestore(){
        var app=RuntimeEnvironment.getApplication();
        app.getSharedPreferences("shortcuts",0).edit().putString("primeTarget",LauncherKeys.RECENT).apply();
        PrimeFeature.persist(app,true);
        Shadows.shadowOf(app).grantPermissions("android.permission.READ_LOGS");
        new PrimeBootReceiver().onReceive(app,new Intent(Intent.ACTION_BOOT_COMPLETED));
        new PrimeBootReceiver().onReceive(app,new Intent(Intent.ACTION_MY_PACKAGE_REPLACED));
        assertNull(Shadows.shadowOf(app).getNextStartedService());
        assertFalse(PrimeFeature.ready(app));
    }
    @Test @Config(sdk=35) public void noServiceOrBootOnModernAndroid(){
        assertFalse(RuntimeEnvironment.getApplication().getResources().getBoolean(R.bool.prime_supported));
        noRestore();
    }
    @Test public void wrongModel(){
        ShadowBuild.setModel("MIBOX4S");
        noRestore();
    }
    @Test public void wrongDevice(){
        ShadowBuild.setDevice("other");
        noRestore();
    }
    @Test public void differentFirmwareHidesShortcutAndKeepsLearningSecond(){
        ReflectionHelpers.setStaticField(Build.class,"DISPLAY","PI.39330 release-keys");
        noRestore();
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            a.buttons();
            View content=a.findViewById(android.R.id.content);
            var matches=new ArrayList<View>();
            content.findViewsWithText(matches,a.getString(R.string.pano_remote_prime),View.FIND_VIEWS_WITH_TEXT);
            assertTrue(matches.isEmpty());
            PanoramaTest.key(a,20);
            PanoramaTest.key(a,23);
            content.findViewsWithText(matches,a.getString(R.string.pano_press),View.FIND_VIEWS_WITH_TEXT);
            assertFalse(matches.isEmpty());
        }
    }
}
