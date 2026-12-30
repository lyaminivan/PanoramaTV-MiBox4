package com.gathin.tvhome;

import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;
import java.util.regex.Pattern;

/** Resolve the language for Panorama activities, notifications and photo jobs. */
final class LauncherLocale {
    // Subtags after the language, so "sr-Latn" and "ar-EG-u-nu-latn" (Arabic with Western digits) pass too.
    private static final Pattern TAG = Pattern.compile("[a-z]{2,3}(-[A-Za-z0-9]{1,8})*");

    private LauncherLocale() {
    }

    /** The Locale for a config tag such as "vi", "pt-BR" or "ar-EG-u-nu-latn", or null for "" or anything that is not a plain tag. */
    static Locale parse(String tag) {
        if (tag == null || !TAG.matcher(tag.trim()).matches()) return null;
        return Locale.forLanguageTag(tag.trim());
    }

    private static final String PREFERENCES = "panorama.language";
    private static final String KEY = "language";

    static String choice(Context context) {
        String tag = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, "");
        return "ru".equals(tag) || "en".equals(tag) ? tag : "";
    }

    static void select(Context context, String language) {
        if (!"".equals(language) && !"ru".equals(language) && !"en".equals(language)) {
            throw new IllegalArgumentException("Unsupported language");
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, language).apply();
    }

    // Only the two translated Panorama interfaces are offered. Do not change
    // Locale.getDefault() or the language of other apps on this TV.
    private static Locale resolve(Context context) {
        Locale requested = parse(choice(context));
        if (requested == null) requested = parse(Config.load(context).locale);
        if (requested == null) {
            requested = context.getResources().getConfiguration().getLocales().get(0);
        }
        String language = requested.getLanguage();
        if ("ru".equals(language) || "en".equals(language)) return requested;
        return Locale.ENGLISH;
    }

    static boolean isEnglish(Context context) {
        return "en".equals(resolve(context).getLanguage());
    }

    static Context wrap(Context base) {
        Configuration c = new Configuration(base.getResources().getConfiguration());
        c.setLocale(resolve(base));
        return base.createConfigurationContext(c);
    }
}
