package com.gathin.tvhome;

import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.provider.Settings;
import android.view.View;
import java.io.*;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;
import static com.gathin.tvhome.PanoramaTest.key;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk={28,35},qualifiers="ru-w960dp-h540dp-land-television-xhdpi")
public class UninstallTest {
    private static void selectLast(PanoramaActivity a){
        key(a,82);
        for(int i=1;i<a.countRows;i++)key(a,20);
    }
    static void handler(String action,String pkg,boolean system,String target){
        var pm=Shadows.shadowOf(RuntimeEnvironment.getApplication().getPackageManager());
        ResolveInfo result=new ResolveInfo();
        result.isDefault=true;
        result.activityInfo=new ActivityInfo();
        result.activityInfo.packageName=pkg;
        result.activityInfo.name=pkg+".Confirm";
        result.activityInfo.exported=true;
        result.activityInfo.enabled=true;
        ApplicationInfo app=new ApplicationInfo();
        app.packageName=pkg;
        app.enabled=true;
        app.flags=system?ApplicationInfo.FLAG_SYSTEM:0;
        result.activityInfo.applicationInfo=app;
        pm.addResolveInfoForIntent(new Intent(action,
                android.net.Uri.fromParts("package",target,null)),result);
    }
    @Test public void onlySystemConfirmsExactTarget() {
        PanoramaTest.installBase();
        String pkg=PanoramaTest.IDS[6];
        handler(Intent.ACTION_UNINSTALL_PACKAGE,"test.untrusted",false,pkg);
        handler(Intent.ACTION_UNINSTALL_PACKAGE,"test.system",true,pkg);
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();a.pick(a.order.indexOf(pkg));
            selectLast(a);assertEquals(5,a.countRows);key(a,23);
            assertEquals(PanoramaActivity.Page.UNINSTALL,a.page);
            assertEquals(0,a.menuIndex);assertEquals(2,a.countRows);
            key(a,23);assertEquals(PanoramaActivity.Page.EDIT,a.page);
            assertEquals(pkg,a.order.get(a.selected));
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            a.onBackPressed();selectLast(a);key(a,23);key(a,20);key(a,23);
            Intent it=Shadows.shadowOf(a).getNextStartedActivity();
            assertNotNull(it);
            assertEquals(Intent.ACTION_UNINSTALL_PACKAGE,it.getAction());
            assertEquals("test.system",it.getComponent().getPackageName());
            assertEquals("package:"+pkg,it.getDataString());
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            assertTrue(a.order.contains(pkg));
            c.pause().resume();assertTrue(a.order.contains(pkg));assertFalse(a.inMenu());
            assertEquals(pkg,a.order.get(a.selected));
            var pm=Shadows.shadowOf(a.getPackageManager());
            pm.removeActivity(new ComponentName(pkg,pkg+".Launch"));pm.deletePackage(pkg);
            c.pause().resume();assertFalse(a.order.contains(pkg));
            assertEquals(PanoramaTest.IDS[7],a.order.get(a.selected));
        }
    }
    @Test public void smallGridAndFallback(){
        String pkg="test.only";PanoramaTest.install(pkg);
        handler(Intent.ACTION_UNINSTALL_PACKAGE,"test.other",false,pkg);
        handler(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,"test.impostor",false,pkg);
        handler(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,"test.settings",true,pkg);
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();a.pick(a.order.indexOf(pkg));selectLast(a);
            assertEquals(4,a.countRows);key(a,23);a.onBackPressed();
            assertEquals(PanoramaActivity.Page.EDIT,a.page);
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            a.onBackPressed();selectLast(a);key(a,23);key(a,20);key(a,23);
            Intent it=Shadows.shadowOf(a).getNextStartedActivity();
            assertNotNull(it);
            assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,it.getAction());
            assertEquals("test.settings",it.getComponent().getPackageName());
            assertEquals("package:"+pkg,it.getDataString());
        }
    }
    @Test public void noTrustedHandlerKeepsTileAndExplains(){
        String pkg="test.only";PanoramaTest.install(pkg);
        handler(Intent.ACTION_UNINSTALL_PACKAGE,"test.impostor",false,pkg);
        handler(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,"test.other",false,pkg);
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();a.pick(a.order.indexOf(pkg));selectLast(a);key(a,23);key(a,20);key(a,23);
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            assertEquals(a.getString(R.string.pano_no_details),org.robolectric.shadows.ShadowToast.getTextOfLatestToast());
            assertEquals(pkg,a.order.get(a.selected));
        }
    }
    @Test public void resumeClearsConfirmationAndRemovingLastAppLeavesSettings(){
        String pkg="test.only";
        PanoramaTest.install(pkg);
        handler(Intent.ACTION_UNINSTALL_PACKAGE,"test.system",true,pkg);
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();
            a.pick(a.order.indexOf(pkg));
            selectLast(a);key(a,23);key(a,20);
            assertEquals(PanoramaActivity.Page.UNINSTALL,a.page);
            c.pause().resume();
            assertFalse(a.inMenu());
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            selectLast(a);key(a,23);
            assertEquals(0,a.menuIndex);
            key(a,20);key(a,23);
            Intent request=Shadows.shadowOf(a).getNextStartedActivity();
            assertEquals("package:"+pkg,request.getDataString());
            var pm=Shadows.shadowOf(a.getPackageManager());
            pm.removeActivity(new ComponentName(pkg,pkg+".Launch"));
            pm.deletePackage(pkg);
            c.pause().resume();
            assertEquals(java.util.Collections.singletonList("@settings"),a.order);
            assertEquals(0,a.selected);
            assertFalse(a.userApp("@settings"));
            key(a,82);assertEquals(3,a.countRows);
        }
    }
    @Test public void replacedAppInvalidatesPendingConfirmation(){
        String pkg="test.replaced";PanoramaTest.install(pkg);
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();a.pick(a.order.indexOf(pkg));selectLast(a);key(a,23);key(a,20);
            assertEquals(PanoramaActivity.Page.UNINSTALL,a.page);
            a.sendBroadcast(new Intent(Intent.ACTION_PACKAGE_REPLACED,android.net.Uri.fromParts("package",pkg,null)));
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(800,TimeUnit.MILLISECONDS);
            assertFalse(a.inMenu());
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            assertEquals(pkg,a.order.get(a.selected));
        }
    }
    @Test public void protectedTargetsAndLateChange(){
        PanoramaTest.installBase();
        String base=BuildConfig.APPLICATION_ID.replaceFirst("[.]preview$","");
        PanoramaTest.install(base);PanoramaTest.install(base+".preview");
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();String pkg=a.order.get(0);
            assertFalse(a.userApp(base));assertFalse(a.userApp(base+".preview"));
            var pm=Shadows.shadowOf(a.getPackageManager());
            var app=pm.getInternalMutablePackageInfo(pkg).applicationInfo;
            // Preserve FLAG_INSTALLED so the rescan does not remove this test package.
            int installed=app.flags;
            handler(Intent.ACTION_UNINSTALL_PACKAGE,"test.system",true,pkg);
            selectLast(a);key(a,23);app.flags=installed|ApplicationInfo.FLAG_SYSTEM;
            key(a,20);key(a,23);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            assertEquals(pkg,a.order.get(a.selected));
            for(int flag:new int[]{ApplicationInfo.FLAG_UPDATED_SYSTEM_APP,ApplicationInfo.FLAG_SYSTEM,ApplicationInfo.FLAG_PERSISTENT}){
                app.flags=installed|flag;
                assertFalse(a.userApp(pkg));
                key(a,82);assertEquals(4,a.countRows);a.onBackPressed();
            }
            app.flags=installed;
            IntentFilter f=new IntentFilter(Intent.ACTION_MAIN);f.addCategory(Intent.CATEGORY_HOME);
            pm.addIntentFilterForActivity(new ComponentName(pkg,pkg+".Launch"),f);
            assertFalse(a.userApp(pkg));key(a,82);assertEquals(4,a.countRows);a.onBackPressed();
            a.pick(a.order.indexOf("@settings"));key(a,82);assertEquals(4,a.countRows);
        }
    }
    @Test public void holdOkThenReplacementBeforeRescanCancelsEvenIfConfirmedImmediately(){
        PanoramaTest.installBase();
        String pkg=PanoramaTest.IDS[0];
        handler(Intent.ACTION_UNINSTALL_PACKAGE,"test.system",true,pkg);
        var clock=Shadows.shadowOf(android.os.Looper.getMainLooper());
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();
            a.dispatchKeyEvent(new android.view.KeyEvent(0,23));
            clock.idleFor(600,TimeUnit.MILLISECONDS);
            a.dispatchKeyEvent(new android.view.KeyEvent(1,23));
            assertEquals(PanoramaActivity.Page.EDIT,a.page);
            for(int i=1;i<a.countRows;i++)key(a,20);
            key(a,23);key(a,20);
            assertEquals(PanoramaActivity.Page.UNINSTALL,a.page);
            assertEquals(1,a.menuIndex);
            a.sendBroadcast(new Intent(Intent.ACTION_PACKAGE_REMOVED,android.net.Uri.fromParts("package",pkg,null))
                    .putExtra(Intent.EXTRA_REPLACING,true));
            clock.idle();
            assertEquals(0,a.menuIndex);
            key(a,20);key(a,23);
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            assertFalse(a.inMenu());
        }
    }

    @Test public void removingTileDuringHoldNeverOpensItsNeighbour(){
        PanoramaTest.installBase();
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();
            String pkg=a.order.get(0);
            a.dispatchKeyEvent(new android.view.KeyEvent(0,23));
            var pm=Shadows.shadowOf(a.getPackageManager());
            pm.removeActivity(new ComponentName(pkg,pkg+".Launch"));
            pm.deletePackage(pkg);
            a.sendBroadcast(new Intent(Intent.ACTION_PACKAGE_REMOVED,android.net.Uri.fromParts("package",pkg,null)));
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(700,TimeUnit.MILLISECONDS);
            a.dispatchKeyEvent(new android.view.KeyEvent(1,23));
            assertFalse(a.order.contains(pkg));
            assertFalse(a.inMenu());
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
        }
    }
    @Test @org.robolectric.annotation.Config(sdk=28)
    @GraphicsMode(GraphicsMode.Mode.NATIVE) public void render() throws Exception {
        PanoramaTest.installBase();
        try(var c=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=c.get();selectLast(a);
            View root=a.findViewById(android.R.id.content);
            for(String name:new String[]{"editor","confirm"}){
                if(name.equals("confirm"))key(a,23);
                assertEquals(name.equals("confirm")?PanoramaActivity.Page.UNINSTALL:PanoramaActivity.Page.EDIT,a.page);
                Thread.sleep(450);
                Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(750,TimeUnit.MILLISECONDS);
                root.measure(View.MeasureSpec.makeMeasureSpec(1920,View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(1080,View.MeasureSpec.EXACTLY));
                root.layout(0,0,1920,1080);
                Bitmap b=Bitmap.createBitmap(1920,1080,Bitmap.Config.ARGB_8888);
                root.draw(new Canvas(b));
                File dir=new File("build/screens/"+a.getPackageName());dir.mkdirs();
                try(OutputStream o=new FileOutputStream(new File(dir,name+".png"))){
                    assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,o));
                }
                b.recycle();
            }
        }
    }
}
