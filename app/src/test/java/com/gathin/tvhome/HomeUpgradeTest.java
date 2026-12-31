package com.gathin.tvhome;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class HomeUpgradeTest {
    @Test public void retiredSceneFallsBackWithoutAssigningShortcuts(){
        var app=RuntimeEnvironment.getApplication();
        app.getSharedPreferences("panorama.saver",0).edit().putInt("defaultScene",5)
            .putInt("delay",2).apply();
        assertNull(Shadows.shadowOf(app).getNextStartedService());
        assertNull(Shadows.shadowOf(app).getNextStartedActivity());
        assertNull(NetflixLinkActivity.target(app));
        Saver saver=new Saver(app);
        assertEquals(Saver.PLACES,saver.selected());
        assertEquals(3,saver.minutes());
    }

    private static Intent launch(String category){
        return new Intent(Intent.ACTION_MAIN).addCategory(category);
    }

    private static void setOtherHome(){
        var pm=RuntimeEnvironment.getApplication().getPackageManager();
        var shadow=Shadows.shadowOf(pm);
        var other=new ComponentName("test.other","test.other.Launcher");
        ResolveInfo result=new ResolveInfo();
        result.activityInfo=shadow.addActivityIfNotPresent(other);
        result.priority=100;
        result.isDefault=true;
        Intent home=launch(Intent.CATEGORY_HOME);
        shadow.addResolveInfoForIntent(home,result);
        assertEquals(other,home.resolveActivity(pm));
    }

    @Test public void homeDoesNotExitOnBack(){
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class,launch(Intent.CATEGORY_HOME)).setup()){
            var a=ctrl.get();
            assertEquals(BuildConfig.APPLICATION_ID,a.getPackageName());
            PanoramaTest.key(a,22);
            a.onBackPressed();
            assertFalse(a.isFinishing());
            assertEquals(0,a.selected);
        }
    }

    @Test public void backFromAppListCollapsesBeforeReturningToOtherLauncher(){
        PanoramaTest.installBase();
        setOtherHome();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class,launch(Intent.CATEGORY_LEANBACK_LAUNCHER)).setup()){
            var a=ctrl.get();
            PanoramaTest.key(a,20);
            assertTrue(a.expanded);
            a.onBackPressed();
            assertFalse(a.isFinishing());
            assertFalse(a.expanded);
            a.onBackPressed();
            assertTrue(a.isFinishing());
        }
    }

    @Test public void reusedActivityFollowsLatestLaunchAndSurvivesRecreation(){
        PanoramaTest.installBase();
        setOtherHome();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class,launch(Intent.CATEGORY_LAUNCHER)).setup()){
            ctrl.newIntent(launch(Intent.CATEGORY_HOME));
            ctrl.recreate();
            ctrl.get().onBackPressed();
            assertFalse(ctrl.get().isFinishing());
            ctrl.newIntent(launch(Intent.CATEGORY_LAUNCHER));
            ctrl.get().onBackPressed();
            assertTrue(ctrl.get().isFinishing());
        }
    }

    @Test public void currentHomeStaysOpenEvenFromAppList(){
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class,launch(Intent.CATEGORY_LEANBACK_LAUNCHER)).setup()){
            var a=ctrl.get();
            assertEquals(a.getPackageName(),launch(Intent.CATEGORY_HOME)
                    .resolveActivity(a.getPackageManager()).getPackageName());
            a.onBackPressed();
            assertFalse(a.isFinishing());
        }
    }
}
