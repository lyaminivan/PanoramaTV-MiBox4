package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Environment;
import android.util.Log;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

/** Settings used by PanoramaTV, with optional overrides from a CleanYourTV theme. */
final class Config {
    private static final String TAG = "TvHome.Config";
    static final String FILE_NAME = "config.json";
    static final String SETTINGS_NAME = "launcher_settings";
    static final String CLOCK_FORMAT_KEY = "clock_format";
    private static final String THEME_REVISION_NAME = "theme_revision";
    private static final String THEME_SIGNATURE_KEY = "theme_signature";

    final String locale;
    final String clockFormat;
    final boolean reducedMotion;

    private Config(String locale, String clockFormat, boolean reducedMotion) {
        this.locale = locale;
        this.clockFormat = clockFormat;
        this.reducedMotion = reducedMotion;
    }

    /** The folder the theme tools push into; null when external storage is unavailable. */
    static File dir(Context ctx) {
        return dir(new File(Environment.getExternalStorageDirectory(), "Android/data/" + ctx.getPackageName() + "/files"),
                () -> ctx.getExternalFilesDir(null));
    }

    /**
     * The primary folder once it exists, else the framework's answer. getExternalFilesDir() also creates the folder
     * on every mounted volume, and a read-only NTFS USB drive stalled that for about 48 s at every cold start (TCL
     * G10, #4868); it still runs on the first start after an install, and while storage is not mounted yet.
     */
    static File dir(File primary, Supplier<File> fallback) {
        return primary.isDirectory() ? primary : fallback.get();
    }

    static Config load(Context ctx) {
        Resources res = ctx.getResources();
        String locale = res.getString(R.string.locale).trim();
        String format = res.getString(R.string.clock_format);
        boolean reduced = res.getBoolean(R.bool.reduced_motion);

        File dir = dir(ctx);
        File file = dir == null ? null : new File(dir, FILE_NAME);
        boolean mounted = Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
        JSONObject json = readOverlay(ctx, file, mounted);
        if (json != null) {
            locale = string(json, "locale", locale);
            format = string(json, CLOCK_FORMAT_KEY, format);
            Object motion = json.opt("reduced_motion");
            if (motion instanceof Boolean) reduced = (Boolean) motion;
        }
        SharedPreferences choices = ctx.getSharedPreferences(SETTINGS_NAME, Context.MODE_PRIVATE);
        // An unavailable volume at boot must not be interpreted as a theme reset.
        if (mounted) syncThemeChoices(choices, dir, file);
        return new Config(locale, choices.getString(CLOCK_FORMAT_KEY, format), reduced);
    }

    private static void syncThemeChoices(SharedPreferences choices, File dir, File config) {
        String token = revisionToken(dir == null ? null : new File(dir, THEME_REVISION_NAME));
        String signature = fileStamp(config) + ":" + token;
        String previous = choices.getString(THEME_SIGNATURE_KEY, null);
        if (signature.equals(previous)) return;
        SharedPreferences.Editor editor = choices.edit();
        // Keep a saved clock format on first launch except after an explicit theme change.
        if (previous != null || !"absent".equals(token)) editor.remove(CLOCK_FORMAT_KEY);
        editor.putString(THEME_SIGNATURE_KEY, signature).apply();
    }

    private static String fileStamp(File file) {
        return file != null && file.isFile() ? file.length() + "@" + file.lastModified() : "absent";
    }

    private static String revisionToken(File file) {
        if (file == null || !file.isFile() || file.length() > 64) return "absent";
        try (InputStream in = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) file.length()];
            int n = in.read(bytes);
            return n > 0 ? new String(bytes, 0, n, StandardCharsets.US_ASCII) : "absent";
        } catch (Exception ignored) {
            return "absent";
        }
    }

    /** Keep a private copy for startup before external storage is available. */
    private static JSONObject readOverlay(Context ctx, File file, boolean mounted) {
        File copy = new File(ctx.getFilesDir(), FILE_NAME);
        if (!mounted) return read(copy);
        JSONObject json = read(file);
        if (json == null) {
            copy.delete();
        } else {
            try (FileOutputStream out = new FileOutputStream(copy)) {
                out.write(json.toString().getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                Log.w(TAG, "Could not cache theme");
            }
        }
        return json;
    }

    private static JSONObject read(File file) {
        if (file == null || !file.isFile()) return null;
        if (file.length() > 64 * 1024) {
            Log.w(TAG, "Ignoring oversized theme");
            return null;
        }
        try (InputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[(int) file.length()];
            int n = 0, r;
            while (n < buf.length && (r = in.read(buf, n, buf.length - n)) > 0) n += r;
            String text = new String(buf, 0, n, StandardCharsets.UTF_8);
            if (text.startsWith("\uFEFF")) text = text.substring(1);   // Windows editors add a BOM
            return new JSONObject(text);
        } catch (Exception e) {
            Log.w(TAG, "Ignoring unreadable theme");
            return null;
        }
    }

    private static String string(JSONObject o, String key, String fallback) {
        Object v = o.opt(key);
        return v instanceof String ? ((String) v).trim() : fallback;
    }
}
