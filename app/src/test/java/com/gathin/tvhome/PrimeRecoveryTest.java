package com.gathin.tvhome;

import android.app.Application;
import android.app.Service;
import android.content.*;
import android.os.Looper;
import android.os.PowerManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class PrimeRecoveryTest {
    private Application app;
    private static final String LOGS="android.permission.READ_LOGS";
    private static final String TARGET="test.player";
    @Before public void setup(){
        PrimePlatformTest.miBox();
        app=RuntimeEnvironment.getApplication();
        shadowOf(app).grantPermissions(LOGS);
        PanoramaTest.install(TARGET);
        app.getSharedPreferences("shortcuts",0).edit().putString("primeTarget",TARGET).apply();
        PrimeService.active=false;
    }
    private void boot(){new PrimeBootReceiver().onReceive(app,new Intent(Intent.ACTION_BOOT_COMPLETED));}
    private void updated(){
        new PrimeBootReceiver().onReceive(app,new Intent(Intent.ACTION_MY_PACKAGE_REPLACED));
    }
    @Test public void updateRestoresOnlyOptedInService(){
        updated();
        assertNull(shadowOf(app).getNextStartedService());
        PrimeFeature.persist(app,true);
        new PrimeBootReceiver().onReceive(app,new Intent(Intent.ACTION_PACKAGE_REPLACED));
        assertNull(shadowOf(app).getNextStartedService());
        updated();
        assertEquals(new ComponentName(app,PrimeService.class),shadowOf(app).getNextStartedService().getComponent());
        assertNull(shadowOf(app).getNextStartedService());
        assertNull(shadowOf(app).getNextStartedActivity());
        assertEquals(TARGET,PrimeFeature.target(app));
        assertTrue(PrimeFeature.enabled(app));
    }
    @Test public void updateDoesNotRestoreWithoutPermissionOrTarget(){
        PrimeFeature.persist(app,true);
        shadowOf(app).denyPermissions(LOGS);
        updated();
        assertNull(shadowOf(app).getNextStartedService());
        shadowOf(app).grantPermissions(LOGS);
        for(String target:new String[]{null,"com.example.removed",app.getPackageName()}){
            app.getSharedPreferences("shortcuts",0).edit().putString("primeTarget",target).apply();
            updated();
            assertNull(shadowOf(app).getNextStartedService());
        }
        assertNull(shadowOf(app).getNextStartedActivity());
    }
    @Test public void bootOnlyAfterExplicitEnable() throws Exception {
        assertFalse(app.getPackageManager().getReceiverInfo(new ComponentName(app,PrimeBootReceiver.class),0).exported);
        boot();
        assertNull(shadowOf(app).getNextStartedService());
        assertEquals(TARGET,PrimeFeature.target(app));
        PrimeFeature.persist(app,true);
        new PrimeBootReceiver().onReceive(app,new Intent(Intent.ACTION_SCREEN_ON));
        assertNull(shadowOf(app).getNextStartedService());
        boot();
        assertEquals(new ComponentName(app,PrimeService.class),shadowOf(app).getNextStartedService().getComponent());
        assertNull(shadowOf(app).getNextStartedActivity());
        PrimeFeature.persist(app,false);
        boot();assertNull(shadowOf(app).getNextStartedService());
    }
    @Test public void skipUnavailableOrRevoked(){
        PrimeFeature.persist(app,true);
        shadowOf(app).denyPermissions(LOGS);
        boot();assertNull(shadowOf(app).getNextStartedService());
        shadowOf(app).grantPermissions(LOGS);
        for(String target:new String[]{null,"com.example.removed",app.getPackageName()}){
            app.getSharedPreferences("shortcuts",0).edit().putString("primeTarget",target).apply();
            boot();assertNull(shadowOf(app).getNextStartedService());
        }
    }
    public static class TestService extends PrimeService {
        int opened,closed;
        @Override ReaderThread newReader(){
            return new ReaderThread(){
                @Override public synchronized void start(){opened++;}
                @Override void shutdown(){TestService.this.closed++;}
            };
        }
    }
    private void screen(boolean on){
        shadowOf(app.getSystemService(PowerManager.class)).setIsInteractive(on);
        app.sendBroadcast(new Intent(on?Intent.ACTION_SCREEN_ON:Intent.ACTION_SCREEN_OFF));
        shadowOf(Looper.getMainLooper()).idle();
    }
    @Test public void sleepWakeAndDuplicateStarts(){
        PrimeFeature.persist(app,true);
        screen(true);
        var ctrl=Robolectric.buildService(TestService.class).create();
        TestService service=ctrl.get();
        try{
            assertEquals(Service.START_STICKY,service.onStartCommand(null,0,1));
            service.onStartCommand(new Intent(),0,2);
            screen(true);assertEquals(1,service.opened);
            updated();
            boot();assertNull(shadowOf(app).getNextStartedService());
            for(int i=1;i<=5;i++){
                screen(false);screen(false);assertEquals(i,service.closed);
                screen(true);screen(true);assertEquals(i+1,service.opened);
            }
            assertNull(shadowOf(app).getNextStartedActivity());
            screen(false);shadowOf(app).denyPermissions(LOGS);screen(true);
            assertEquals(6,service.opened);
            assertTrue(shadowOf(service).isStoppedBySelf());
        }finally{ctrl.destroy();}
        assertEquals(service.opened,service.closed);
    }
    @Test public void restartWhileAsleep(){
        screen(false);PrimeFeature.persist(app,true);
        var ctrl=Robolectric.buildService(TestService.class).create();
        TestService service=ctrl.get();
        try{
            assertEquals(Service.START_STICKY,service.onStartCommand(null,0,1));
            assertEquals(0,service.opened);
            screen(true);assertEquals(1,service.opened);
            PrimeFeature.persist(app,false);
            assertEquals(Service.START_NOT_STICKY,service.onStartCommand(null,0,2));
            assertEquals(1,service.closed);
            screen(true);assertEquals(1,service.opened);
        }finally{ctrl.destroy();}
    }
    @Test public void disableAndResetFromPanel(){
        for(boolean reset:new boolean[]{false,true}){
            PrimeFeature.persist(app,true);
            try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
                var a=ctrl.get();
                for(int key:new int[]{19,23,20,20,20,20,20,23,20,23,20})PanoramaTest.key(a,key);
                if(reset){PanoramaTest.key(a,20);PanoramaTest.key(a,20);}
                PanoramaTest.key(a,23);
                assertFalse(PrimeFeature.enabled(app));
                assertEquals(reset?null:TARGET,PrimeFeature.target(app));
                updated();assertNull(shadowOf(app).getNextStartedService());
                boot();assertNull(shadowOf(app).getNextStartedService());
            }
        }
    }
}
