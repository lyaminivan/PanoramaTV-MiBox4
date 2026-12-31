package com.gathin.tvhome;

import android.app.Application;
import android.app.Service;
import android.content.Intent;
import android.os.PowerManager;
import android.os.SystemClock;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import static com.gathin.tvhome.PanoramaTest.key;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class PrimeDispatchTest {
    private static final String LOGS="android.permission.READ_LOGS";
    private Application app;

    @Before public void setup(){
        PrimePlatformTest.miBox();
        app=RuntimeEnvironment.getApplication();
        PanoramaTest.installBase();
        shadowOf(app).grantPermissions(LOGS);
        shadowOf(app.getSystemService(PowerManager.class)).setIsInteractive(true);
        PrimeFeature.persist(app,false);
    }

    private void save(String value){
        app.getSharedPreferences("shortcuts",0).edit().putString("primeTarget",value).apply();
    }

    // No system log process in local tests. Simulate an accepted record from the current reader.
    public static class DispatchService extends PrimeService {
        ReaderThread source;
        @Override ReaderThread newReader(){
            return source=new ReaderThread(){
                @Override public synchronized void start(){}
                @Override void shutdown(){}
            };
        }
        void button(){press(source,SystemClock.elapsedRealtime());}
    }

    @Test public void onlyCurrentReaderCanLaunchSelectedApp(){
        save(PanoramaTest.IDS[1]);
        PrimeFeature.persist(app,true);
        NetflixLinkActivity.assign(app,PanoramaTest.IDS[0]);
        var ctrl=Robolectric.buildService(DispatchService.class).create();
        try{
            var s=ctrl.get();
            assertEquals(Service.START_STICKY,s.onStartCommand(null,0,1));
            assertNotNull(s.source);
            s.press(s.source,SystemClock.elapsedRealtime()-1501);
            s.press(s.new ReaderThread(),SystemClock.elapsedRealtime());
            assertNull(shadowOf(app).getNextStartedActivity());
            s.button();
            var intent=shadowOf(app).getNextStartedActivity();
            assertEquals(PanoramaTest.IDS[1],intent.getComponent().getPackageName());
            assertNull(shadowOf(app).getNextStartedActivity());
            shadowOf(app).denyPermissions(LOGS);
            s.button();
            assertNull(shadowOf(app).getNextStartedActivity());
            assertTrue(shadowOf(s).isStoppedBySelf());
        }finally{ctrl.destroy();}
    }

    @Test public void primeRecentsAreOneShotAndIndependentOfNetflix(){
        save(LauncherKeys.RECENT);
        PrimeFeature.persist(app,true);
        var ctrl=Robolectric.buildService(DispatchService.class).create();
        try{
            var s=ctrl.get();
            s.onStartCommand(null,0,1);
            s.button();
            var valid=shadowOf(app).getNextStartedActivity();
            assertEquals(NetflixLinkActivity.RECENTS,valid.getAction());
            assertFalse(NetflixLinkActivity.consumeRecents(app,new Intent(valid).putExtra("request","forged")));
            assertTrue(NetflixLinkActivity.consumeRecents(app,valid));
            assertFalse(NetflixLinkActivity.consumeRecents(app,valid));
            assertNull(NetflixLinkActivity.target(app));
            s.button();
            var pending=shadowOf(app).getNextStartedActivity();
            NetflixLinkActivity.assign(app,LauncherKeys.RECENT);
            PrimeFeature.persist(app,false);
            assertFalse(NetflixLinkActivity.consumeRecents(app,pending));
        }finally{ctrl.destroy();}
    }

    @Test public void recentsRechecksSourceAfterPermissionLossOrChangeOfTarget(){
        save(LauncherKeys.RECENT);
        PrimeFeature.persist(app,true);
        NetflixLinkActivity.assign(app,LauncherKeys.RECENT);
        Intent pending=NetflixLinkActivity.requestRecents(app,true);
        shadowOf(app).denyPermissions(LOGS);
        assertFalse(NetflixLinkActivity.consumeRecents(app,pending));
        shadowOf(app).grantPermissions(LOGS);
        pending=NetflixLinkActivity.requestRecents(app,true);
        save(PanoramaTest.IDS[0]);
        assertFalse(NetflixLinkActivity.consumeRecents(app,pending));
        save(LauncherKeys.RECENT);
        pending=NetflixLinkActivity.requestRecents(app,false);
        NetflixLinkActivity.assign(app,null);
        assertFalse(NetflixLinkActivity.consumeRecents(app,pending));
    }

    @Test public void temporaryConsentDoesNotSurviveServiceStopUpdateOrBoot(){
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            a.buttons();
            for(int k:new int[]{20,23,23,23,20,23,20,23})key(a,k);
            assertTrue(PrimeFeature.ready(app));
            assertFalse(PrimeFeature.autostart(app));
            assertNotNull(shadowOf(app).getNextStartedService());
            for(String action:new String[]{Intent.ACTION_BOOT_COMPLETED,Intent.ACTION_MY_PACKAGE_REPLACED}){
                new PrimeBootReceiver().onReceive(app,new Intent(action));
                assertNull(shadowOf(app).getNextStartedService());
            }
            var service=Robolectric.buildService(DispatchService.class).create();
            try{
                assertEquals(Service.START_NOT_STICKY,service.get().onStartCommand(null,0,1));
            }finally{service.destroy();}
            assertFalse(PrimeFeature.ready(app));
            assertFalse(PrimeFeature.enabled(app));
            assertEquals(LauncherKeys.RECENT,PrimeFeature.target(app));
        }
    }

    @Test public void changingTargetCancelsActiveConsentEvenWithPermission(){
        save(LauncherKeys.RECENT);
        PrimeFeature.persist(app,true);
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            a.buttons();
            for(int k:new int[]{20,23,23,20,23})key(a,k);
            assertEquals(PanoramaTest.IDS[0],PrimeFeature.target(a));
            assertTrue(PrimeFeature.allowed(a));
            assertFalse(PrimeFeature.enabled(a));
            assertFalse(PrimeFeature.start(a));
            assertNull(shadowOf(app).getNextStartedService());
            assertNotNull(shadowOf(app).getNextStoppedService());
        }
    }
}
