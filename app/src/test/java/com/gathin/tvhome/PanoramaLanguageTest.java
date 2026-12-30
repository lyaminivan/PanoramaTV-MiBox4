package com.gathin.tvhome;

import static org.junit.Assert.*;
import static com.gathin.tvhome.PanoramaTest.key;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.Locale;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28,qualifiers="en-w960dp-h540dp-land-television-xhdpi")
public class PanoramaLanguageTest {
    private static boolean containsText(View v,String expected){
        if(v instanceof TextView && expected.contentEquals(((TextView)v).getText()))return true;
        if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++)
                if(containsText(group.getChildAt(i),expected))return true;
        }
        return false;
    }
    private static void see(PanoramaActivity a,String expected){
        assertTrue("Missing: "+expected,containsText(a.findViewById(android.R.id.content),expected));
    }
    private static void openLanguage(PanoramaActivity a){
        key(a,19);key(a,23);
        assertEquals(8,a.countRows);
        for(int i=0;i<7;i++)key(a,20);
        key(a,23);
        assertEquals(3,a.countRows);
        see(a,"Русский");see(a,"English");
    }
    @Test public void uninstallUsesTheSelectedLanguageAndDefaultsToCancel(){
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            for(String tag:new String[]{"en","ru"}){
                LauncherLocale.select(ctrl.get(),tag);
                ctrl.recreate();
                var a=ctrl.get();
                boolean russian="ru".equals(tag);
                key(a,82);see(a,russian?"Удалить приложение":"Uninstall app");
                for(int i=1;i<a.countRows;i++)key(a,20);
                key(a,23);see(a,russian?"Продолжить удаление":"Continue uninstall");
                see(a,russian?"Отмена":"Cancel");assertEquals(0,a.menuIndex);
            }
        }
    }
    @Test public void remoteSwitchSurvivesRecreationWithoutChangingOtherPreferences(){
        PanoramaTest.installBase();
        Context app=RuntimeEnvironment.getApplication();
        Locale system=Locale.getDefault();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();
            assertEquals("Settings",a.label("@settings"));
            a.getSharedPreferences("backgrounds",0).edit().putInt(PanoramaTest.IDS[0],8).apply();
            a.saver.select(Saver.POND);
            openLanguage(a);see(a,"Follow TV language");
            key(a,20);key(a,23);
            assertEquals("ru",LauncherLocale.choice(app));
            ctrl.recreate();a=ctrl.get();
            assertEquals("Настройки",a.label("@settings"));
            assertEquals("Пруд с карпами",a.saver.title(a.saver.selected()));
            assertEquals(8,a.getSharedPreferences("backgrounds",0).getInt(PanoramaTest.IDS[0],-1));
            openLanguage(a);see(a,"Как на телевизоре");assertEquals(1,a.menuIndex);
            key(a,19);key(a,23);
            assertEquals("",LauncherLocale.choice(app));
            ctrl.recreate();a=ctrl.get();
            assertEquals("Settings",a.label("@settings"));
            assertEquals("Koi pond",a.saver.title(a.saver.selected()));
            assertEquals(system,Locale.getDefault());
        }
    }
    @Test @Config(qualifiers="ru-w960dp-h540dp-land-television-xhdpi")
    public void englishOverrideOnRussianTv(){
        Context app=RuntimeEnvironment.getApplication();
        assertFalse(LauncherLocale.isEnglish(app));
        LauncherLocale.select(app,"en");
        PanoramaTest.installBase();
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            var a=ctrl.get();assertEquals("Settings",a.label("@settings"));
            key(a,19);key(a,23);see(a,"Control Center");see(a,"Language");see(a,"English");
            key(a,20);key(a,20);key(a,20);key(a,23);see(a,"Screensaver gallery");
            assertEquals("Places",a.saver.title(a.saver.selected()));
            assertEquals("ru",app.getResources().getConfiguration().getLocales().get(0).getLanguage());
        }
    }
    @Test @Config(qualifiers="fr")
    public void unsupportedLanguageUsesEnglish(){
        Context app=RuntimeEnvironment.getApplication();
        assertTrue(LauncherLocale.isEnglish(app));
        assertEquals("Control Center",LauncherLocale.wrap(app).getString(R.string.pano_control));
    }
}
