package com.yeshwanth.wakewayai;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

public class LanguageManager {

    private static final String PREF_NAME = "WakeWaySettings";
    private static final String KEY_LANGUAGE = "language";

    // =========================================================
    // APPLY SAVED LANGUAGE
    // =========================================================

    public static Context applyLanguage(Context context) {

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        String languageCode =
                preferences.getString(
                        KEY_LANGUAGE,
                        "en"
                );

        return updateResources(
                context,
                languageCode
        );
    }

    // =========================================================
    // SAVE LANGUAGE
    // =========================================================

    public static void setLanguage(
            Context context,
            String languageCode
    ) {

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        preferences.edit()
                .putString(
                        KEY_LANGUAGE,
                        languageCode
                )
                .apply();
    }

    // =========================================================
    // UPDATE RESOURCES
    // =========================================================

    private static Context updateResources(
            Context context,
            String languageCode
    ) {

        Locale locale =
                new Locale(languageCode);

        Locale.setDefault(locale);

        Configuration configuration =
                new Configuration(
                        context.getResources()
                                .getConfiguration()
                );

        configuration.setLocale(locale);

        return context.createConfigurationContext(
                configuration
        );
    }

    // =========================================================
    // GET CURRENT LANGUAGE
    // =========================================================

    public static String getLanguage(
            Context context
    ) {

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        return preferences.getString(
                KEY_LANGUAGE,
                "en"
        );
    }
}
