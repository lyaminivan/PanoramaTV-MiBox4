package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowEnvironment;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=28)
public class ThemePreferencesTest {
    @Rule public TemporaryFolder storage = new TemporaryFolder();
    private Context app;
    private SharedPreferences choices;
    private Path theme;

    @Before public void mountTheme() throws Exception {
        app = RuntimeEnvironment.getApplication();
        ShadowEnvironment.setExternalStorageDirectory(storage.getRoot().toPath());
        ShadowEnvironment.setExternalStorageState(Environment.MEDIA_MOUNTED);
        theme = storage.newFolder("Android", "data", app.getPackageName(), "files").toPath();
        Files.write(theme.resolve(Config.FILE_NAME), "{\"clock_format\":\"12\",\"locale\":\"ru\",\"reduced_motion\":false}".getBytes(StandardCharsets.UTF_8));
        choices = app.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE);
        choices.edit().putString(Config.CLOCK_FORMAT_KEY, "24").putLong("settings_revision", 42L).apply();
    }

    @Test public void firstLoadRecordsSignatureAndKeepsExistingChoices() {
        assertEquals("24", Config.load(app).clockFormat);
        String signature = choices.getString("theme_signature", null);
        assertNotNull(signature);
        assertEquals("24", Config.load(app).clockFormat);
        assertEquals(signature, choices.getString("theme_signature", null));
        assertEquals(42L, choices.getLong("settings_revision", 0L));
    }

    @Test public void revisionChangeResetsOverridesImmediatelyAndOnlyOnce() throws Exception {
        assertEquals("24", Config.load(app).clockFormat);
        String before = choices.getString("theme_signature", null);
        Files.write(theme.resolve("theme_revision"), "v2".getBytes(StandardCharsets.US_ASCII));

        assertEquals("12", Config.load(app).clockFormat);
        assertFalse(choices.contains(Config.CLOCK_FORMAT_KEY));
        assertNotEquals(before, choices.getString("theme_signature", null));
        assertEquals(42L, choices.getLong("settings_revision", 0L));

        choices.edit().putString(Config.CLOCK_FORMAT_KEY, "system").apply();
        assertEquals("system", Config.load(app).clockFormat);
    }

    @Test public void storageUnavailableAtBootRetainsLanguageMotionAndSavedFormat() {
        Config config = Config.load(app);
        assertEquals("ru", config.locale);
        assertFalse(config.reducedMotion);
        String signature = choices.getString("theme_signature", null);
        ShadowEnvironment.setExternalStorageState(Environment.MEDIA_UNMOUNTED);
        Config boot = Config.load(app);
        assertEquals("ru", boot.locale);
        assertFalse(boot.reducedMotion);
        assertEquals("24", boot.clockFormat);
        assertEquals(signature, choices.getString("theme_signature", null));
    }

    @Test public void malformedThemeUsesBuiltInDefaults() throws Exception {
        Files.write(theme.resolve(Config.FILE_NAME), "{".getBytes(StandardCharsets.UTF_8));
        choices.edit().remove(Config.CLOCK_FORMAT_KEY).apply();
        Config config = Config.load(app);
        assertEquals("", config.locale);
        assertTrue(config.reducedMotion);
        assertEquals("24", config.clockFormat);
    }
}
