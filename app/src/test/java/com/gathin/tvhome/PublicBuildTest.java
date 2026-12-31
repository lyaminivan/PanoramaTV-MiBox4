package com.gathin.tvhome;

import static org.junit.Assert.*;
import android.content.Context;
import android.content.Intent;
import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.content.res.XmlResourceParser;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28)
public class PublicBuildTest {
    @Test public void displaySizeChangesAreHandledByAndroid() throws Exception {
        Context app=RuntimeEnvironment.getApplication();
        for(Class<?> type:new Class<?>[]{PanoramaActivity.class,SeasonGallery.class,ClockActivity.class}){
            ActivityInfo info=app.getPackageManager().getActivityInfo(new ComponentName(app,type),0);
            assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,info.screenOrientation);
            assertEquals(0,info.configChanges & (ActivityInfo.CONFIG_ORIENTATION|ActivityInfo.CONFIG_SCREEN_SIZE));
        }
    }
    @Test public void onlyDeclaredLauncherAndOptInShortcutPermissionsOnPie() throws Exception {
        Context app=RuntimeEnvironment.getApplication();
        PackageInfo pkg=app.getPackageManager().getPackageInfo(app.getPackageName(),PackageManager.GET_PERMISSIONS);
        assertEquals(new HashSet<>(Arrays.asList("android.permission.INTERNET",
                "android.permission.ACCESS_NETWORK_STATE","android.permission.REQUEST_DELETE_PACKAGES",
                "android.permission.FOREGROUND_SERVICE","android.permission.READ_LOGS","android.permission.RECEIVE_BOOT_COMPLETED")),
                new HashSet<>(Arrays.asList(pkg.requestedPermissions)));
        assertEquals(0,app.getApplicationInfo().flags & ApplicationInfo.FLAG_ALLOW_BACKUP);
        assertFalse(new Saver(app).online());
        assertNull(NetflixLinkActivity.target(app));
        assertNull(PrimeFeature.target(app));
        assertFalse(PrimeFeature.enabled(app));
    }

    @Test public void cloudBackupAndDeviceTransferExcludeAllStorageDomains() throws Exception {
        var resources = RuntimeEnvironment.getApplication().getResources();
        Set<String> sections = new HashSet<>();
        try (XmlResourceParser xml = resources.getXml(R.xml.data_extraction_rules)) {
            int event = xml.next();
            if (event == XmlResourceParser.START_DOCUMENT) event = xml.nextTag();
            assertEquals(XmlResourceParser.START_TAG, event);
            assertEquals("data-extraction-rules", xml.getName());
            while (xml.nextTag() == XmlResourceParser.START_TAG) {
                assertTrue(sections.add(xml.getName()));
                Set<String> domains = new HashSet<>();
                while (xml.nextTag() == XmlResourceParser.START_TAG) {
                    assertEquals("exclude", xml.getName());
                    assertEquals(".", xml.getAttributeValue(null, "path"));
                    assertTrue(domains.add(xml.getAttributeValue(null, "domain")));
                    assertEquals(XmlResourceParser.END_TAG, xml.nextTag());
                }
                assertEquals(Set.of("root", "file", "database", "sharedpref", "external",
                        "device_root", "device_file", "device_database", "device_sharedpref"), domains);
            }
        }
        assertEquals(Set.of("cloud-backup", "device-transfer"), sections);
    }

    @Test public void creditsIncludeAdaptedScenesAndIcons() throws Exception {
        Context app=RuntimeEnvironment.getApplication();
        for(String[] item:new String[][]{
            {"Orrery-LICENSE.txt","Copyright (c) 2026 magicdude4eva"},
            {"WinterCabin-LICENSE.txt","Copyright (c) 2026 TylerBuza"},
            {"NOTICES.txt","Google Material Icons"},
            {"NOTICES.txt","TV Remote Mapper"}}){
            try(java.io.InputStream in=app.getAssets().open(item[0])){
                String text=new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
                assertTrue(item[0],text.contains(item[1]));
                if(item[0].endsWith("-LICENSE.txt")){
                    assertTrue(text.contains("Copyright (c) 2026 Gathin"));
                    assertTrue(text.contains("Permission is hereby granted"));
                }
            }
        }
    }

    @Test public void sameActivityHandlesLauncherPickerAndAppList() {
        Context app=RuntimeEnvironment.getApplication();
        for(String category:new String[]{Intent.CATEGORY_HOME,
                Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER}){
            Intent query=new Intent(Intent.ACTION_MAIN).addCategory(category)
                    .setPackage(app.getPackageName());
            int flags=Intent.CATEGORY_HOME.equals(category)?PackageManager.MATCH_DEFAULT_ONLY:0;
            var handlers=app.getPackageManager().queryIntentActivities(query,flags);
            assertEquals(category,1,handlers.size());
            ActivityInfo info=handlers.get(0).activityInfo;
            assertEquals(PanoramaActivity.class.getName(),info.name);
            assertTrue(info.enabled && info.exported);
        }
    }

    @Test public void applicationIdentityAndNotices() throws Exception {
        Context app=RuntimeEnvironment.getApplication();
        assertEquals("org.panoramatv.androidtv",app.getPackageName());
        assertEquals("PanoramaTV",app.getString(R.string.pano_app_label));
        assertEquals("1.0.0",BuildConfig.VERSION_NAME);
        assertEquals(2,BuildConfig.VERSION_CODE);
        for(String file:new String[]{"RemoteMapper-LICENSE.txt","CleanYourTV-LICENSE.txt","COMMONS.txt","RUNTIME.txt","Apache-2.0.txt",
                "FONT-LICENSE-OFL.txt","ICONS-LICENSE-FLUENT-EMOJI.txt","seasons/sources.txt"}){
            try(java.io.InputStream in=app.getAssets().open(file)){assertTrue(file,in.read()!=-1);}
        }
    }
}
