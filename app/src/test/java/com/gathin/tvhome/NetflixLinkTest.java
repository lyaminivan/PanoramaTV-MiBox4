package com.gathin.tvhome;

import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import static org.junit.Assert.*;
import static com.gathin.tvhome.PanoramaTest.key;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class NetflixLinkTest {
    private static Intent view(String url){return new Intent(Intent.ACTION_VIEW,Uri.parse(url));}
    private static Intent open(Intent input){
        try(var ctrl=Robolectric.buildActivity(NetflixLinkActivity.class,input).create()){
            assertTrue(ctrl.get().isFinishing());
            return Shadows.shadowOf(ctrl.get()).getNextStartedActivity();
        }
    }
    @Test public void menuSaveChangeReset(){
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            PanoramaActivity a=ctrl.get();
            ComponentName name=new ComponentName(a,NetflixLinkActivity.class);
            PackageManager pm=a.getPackageManager();
            for(int i:new int[]{19,23,20,20,20,20,20,23,23,20,23})key(a,i);
            assertNull(NetflixLinkActivity.target(a));
            key(a,23);
            assertEquals(PanoramaTest.IDS[0],NetflixLinkActivity.target(a));
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED,pm.getComponentEnabledSetting(name));
            for(int i:new int[]{23,20,20,20,23,23})key(a,i);
            assertEquals(PanoramaTest.IDS[1],NetflixLinkActivity.target(a));
            key(a,23);key(a,23);
            assertNull(NetflixLinkActivity.target(a));
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,pm.getComponentEnabledSetting(name));
        }
    }
    @Test public void exactLinkOnly(){
        Context c=RuntimeEnvironment.getApplication();
        PanoramaTest.install("com.example.tv");
        NetflixLinkActivity.assign(c,"com.example.tv");
        for(String url:new String[]{"nflx://www.netflix.com/watch","https://www.netflix.com/","nflx://other/","nflx://www.netflix.com/?pkg=test","nflx://www.netflix.com/#play"})
            assertNull(open(view(url)));
        assertNull(open(view(NetflixLinkActivity.LINK).setAction(Intent.ACTION_SEND)));
        Intent launch=open(view(NetflixLinkActivity.LINK).putExtra("target","wrong.package"));
        assertEquals("com.example.tv",launch.getComponent().getPackageName());
        assertFalse(launch.hasExtra("target"));
        assertEquals("com.example.tv",c.getSharedPreferences("shortcuts",0).getString("recent",""));
        NetflixLinkActivity.assign(c,null);
        assertNull(open(view(NetflixLinkActivity.LINK)));
    }
    @Test public void unavailableAndSelf(){
        Context c=RuntimeEnvironment.getApplication();
        for(String target:new String[]{"com.example.removed",c.getPackageName()}){
            NetflixLinkActivity.assign(c,target);
            assertNull(open(view(NetflixLinkActivity.LINK)));
        }
    }
    @Test public void onlyOneInternalRequestCanOpenRecentApps(){
        Context app=RuntimeEnvironment.getApplication();
        NetflixLinkActivity.assign(app,LauncherKeys.RECENT);
        Intent raw=new Intent(app,PanoramaActivity.class).setAction(NetflixLinkActivity.RECENTS);
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class,raw).setup()){
            assertFalse(ctrl.get().inMenu());
        }
        Intent handoff=open(view(NetflixLinkActivity.LINK));
        assertFalse(NetflixLinkActivity.consumeRecents(app,raw.putExtra("request","unexpected")));
        assertTrue(NetflixLinkActivity.consumeRecents(app,handoff));
        assertFalse(NetflixLinkActivity.consumeRecents(app,handoff));
        Intent previous=open(view(NetflixLinkActivity.LINK));
        NetflixLinkActivity.assign(app,null);
        assertFalse(NetflixLinkActivity.consumeRecents(app,previous));
    }
    @Test public void recents(){
        Context c=RuntimeEnvironment.getApplication();
        NetflixLinkActivity.assign(c,LauncherKeys.RECENT);
        Intent launch=open(view(NetflixLinkActivity.LINK));
        assertEquals(NetflixLinkActivity.RECENTS,launch.getAction());
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class,launch).setup()){
            assertTrue(ctrl.get().inMenu());
            ctrl.get().onBackPressed();
            assertFalse(ctrl.get().inMenu());
        }
    }
}
