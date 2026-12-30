package com.gathin.tvhome;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import java.util.Locale;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@org.robolectric.annotation.Config(sdk=28, qualifiers="w960dp-h540dp-land-television-xhdpi")
public class LauncherArtworkTest {
    private static void checkTvLayout(int width, int height) {
        PanoramaTest.installBase();
        try (var controller = Robolectric.buildActivity(PanoramaActivity.class).setup()) {
            controller.get().pick(7);
            controller.recreate();
            PanoramaActivity home = controller.get();
            assertEquals(7, home.selected);
            assertTrue(home.expanded);
            assertEquals(width, home.getResources().getDisplayMetrics().widthPixels);
            assertEquals(height, home.getResources().getDisplayMetrics().heightPixels);
            ViewGroup content = home.findViewById(android.R.id.content);
            View root = content.getChildAt(0);
            View background = ((ViewGroup) root).getChildAt(0);
            assertEquals(width, background.getLayoutParams().width);
            assertEquals(height, background.getLayoutParams().height);
            PanoramaTest.key(home, 19);
            assertEquals(1, home.selected);
        }
    }

    @Test @org.robolectric.annotation.Config(qualifiers="w1280dp-h720dp-land-television-mdpi")
    public void hdTvPreservesFocusOnRecreation() {
        checkTvLayout(1280, 720);
    }

    @Test @org.robolectric.annotation.Config(qualifiers="w1920dp-h1080dp-land-television-xhdpi")
    public void ultraHdTvPreservesFocusOnRecreation() {
        checkTvLayout(3840, 2160);
    }

    private static Bitmap draw(int resource, Locale locale, int width, int height) {
        Configuration override = new Configuration();
        override.setLocale(locale);
        Context context = RuntimeEnvironment.getApplication().createConfigurationContext(override);
        Drawable drawable = context.getDrawable(resource);
        assertNotNull(drawable);
        assertEquals(width, drawable.getIntrinsicWidth());
        assertEquals(height, drawable.getIntrinsicHeight());
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(new Canvas(bitmap));
        return bitmap;
    }

    private static void checkTvBanners(int scale) {
        int width = 320 * scale, height = 180 * scale;
        Bitmap en = draw(R.drawable.panorama, Locale.ENGLISH, width, height);
        Bitmap ru = draw(R.drawable.panorama, Locale.forLanguageTag("ru"), width, height);
        int englishInk = 0, russianInk = 0, different = 0;
        int englishTag = 0, russianTag = 0, tagDifference = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int a = en.getPixel(x, y);
                int b = ru.getPixel(x, y);
                if (y >= 68 * scale && y < 122 * scale) {
                    if (a == Color.WHITE) englishInk++;
                    if (b == Color.WHITE) russianInk++;
                    if ((a == Color.WHITE) != (b == Color.WHITE)) different++;
                } else if (x >= 218 * scale && y < 45 * scale) {
                    if (a == Color.WHITE) englishTag++;
                    if (b == Color.WHITE) russianTag++;
                    if ((a == Color.WHITE) != (b == Color.WHITE)) tagDifference++;
                } else {
                    // The same photo is used in both locales. Allow for gradient dithering.
                    assertTrue(Math.abs(Color.red(a) - Color.red(b)) <= 2);
                    assertTrue(Math.abs(Color.green(a) - Color.green(b)) <= 2);
                    assertTrue(Math.abs(Color.blue(a) - Color.blue(b)) <= 2);
                }
            }
        }
        assertTrue("Both titles must be visible", englishInk > 100 && russianInk > 100);
        assertTrue("The Cyrillic title must differ from the English one", different > 100);
        if ("preview".equals(BuildConfig.FLAVOR)) {
            assertTrue("Both badges must be visible", englishTag > 30 && russianTag > 30);
            assertTrue("The Preview badge must be localized", tagDifference > 30);
        } else {
            assertEquals("Home has no badge", 0, englishTag + russianTag);
        }
    }

    @Test public void xhdpiTvBannersKeepTheLogoAndLocalizeTheTitle() {
        checkTvBanners(1);
    }

    @Test @org.robolectric.annotation.Config(qualifiers="w960dp-h540dp-land-television-xxxhdpi")
    public void xxxhdpiTvBannersKeepTheLogoAndLocalizeTheTitle() {
        checkTvBanners(2);
    }

    @Test public void settingsGearKeepsItsTransparentCenterAndSolidRim() {
        Bitmap gear = draw(R.drawable.ic_settings, Locale.ENGLISH, 44, 44);
        assertEquals(Color.TRANSPARENT, gear.getPixel(22, 22));
        assertEquals(Color.TRANSPARENT, gear.getPixel(0, 0));
        assertEquals(Color.WHITE, gear.getPixel(22, 11));
        assertEquals(Color.WHITE, gear.getPixel(22, 33));
    }
}
