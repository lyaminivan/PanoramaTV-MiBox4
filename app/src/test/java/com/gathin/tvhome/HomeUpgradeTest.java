package com.gathin.tvhome;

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

    @Test public void homeDoesNotExitOnBack(){
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            assertEquals(BuildConfig.APPLICATION_ID,a.getPackageName());
            PanoramaTest.key(a,22);
            a.onBackPressed();
            assertFalse(a.isFinishing());
            assertEquals(0,a.selected);
        }
    }
}
