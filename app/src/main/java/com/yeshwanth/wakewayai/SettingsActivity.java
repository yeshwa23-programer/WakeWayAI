package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;


public class SettingsActivity extends AppCompatActivity {

    // =========================================================
    // UI
    // =========================================================

    private ImageView btnBack;

    private Switch switchNotifications;
    private Switch switchVoice;
    private Switch switchLocation;

    private TextView tvLanguage;
    private TextView tvTheme;


    // =========================================================
    // PREFERENCES
    // =========================================================

    private SharedPreferences preferences;

    private static final String PREF_NAME =
            "WakeWaySettings";

    private static final String KEY_NOTIFICATIONS =
            "notifications";

    private static final String KEY_VOICE =
            "voice";

    private static final String KEY_LOCATION =
            "location";

    private static final String KEY_LANGUAGE =
            "language";

    private static final String KEY_THEME =
            "theme";


    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_settings);


        // =====================================================
        // PREFERENCES
        // =====================================================

        preferences = getSharedPreferences(
                PREF_NAME,
                MODE_PRIVATE
        );


        // =====================================================
        // FIND VIEWS
        // =====================================================

        btnBack =
                findViewById(R.id.btn_back);

        switchNotifications =
                findViewById(R.id.switch_notifications);

        switchVoice =
                findViewById(R.id.switch_voice);

        switchLocation =
                findViewById(R.id.switch_location);

        tvLanguage =
                findViewById(R.id.tv_language);

        tvTheme =
                findViewById(R.id.tv_theme);


        // =====================================================
        // LOAD SAVED SETTINGS
        // =====================================================

        loadSavedSettings();


        // =====================================================
        // BACK BUTTON
        // =====================================================

        btnBack.setOnClickListener(
                v -> finish()
        );


        // =====================================================
        // NOTIFICATIONS
        // =====================================================

        switchNotifications.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    preferences.edit()
                            .putBoolean(
                                    KEY_NOTIFICATIONS,
                                    isChecked
                            )
                            .apply();

                    if (buttonView.isPressed()) {

                        Toast.makeText(
                                this,
                                isChecked
                                        ? getString(
                                        R.string.notifications_enabled
                                )
                                        : getString(
                                        R.string.notifications_disabled
                                ),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );


        // =====================================================
        // VOICE ASSISTANT
        // =====================================================

        switchVoice.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    preferences.edit()
                            .putBoolean(
                                    KEY_VOICE,
                                    isChecked
                            )
                            .apply();

                    if (buttonView.isPressed()) {

                        Toast.makeText(
                                this,
                                isChecked
                                        ? getString(
                                        R.string.voice_enabled
                                )
                                        : getString(
                                        R.string.voice_disabled
                                ),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );


        // =====================================================
        // LOCATION
        // =====================================================

        switchLocation.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    preferences.edit()
                            .putBoolean(
                                    KEY_LOCATION,
                                    isChecked
                            )
                            .apply();

                    if (buttonView.isPressed()) {

                        Toast.makeText(
                                this,
                                isChecked
                                        ? getString(
                                        R.string.location_enabled
                                )
                                        : getString(
                                        R.string.location_disabled
                                ),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );


        // =====================================================
        // LANGUAGE
        // =====================================================

        tvLanguage.setOnClickListener(
                v -> showLanguageDialog()
        );


        // =====================================================
        // THEME
        // =====================================================

        tvTheme.setOnClickListener(
                v -> showThemeDialog()
        );
    }


    // =========================================================
    // LOAD SAVED SETTINGS
    // =========================================================

    private void loadSavedSettings() {

        boolean notifications =
                preferences.getBoolean(
                        KEY_NOTIFICATIONS,
                        true
                );

        boolean voice =
                preferences.getBoolean(
                        KEY_VOICE,
                        true
                );

        boolean location =
                preferences.getBoolean(
                        KEY_LOCATION,
                        true
                );


        switchNotifications.setChecked(
                notifications
        );

        switchVoice.setChecked(
                voice
        );

        switchLocation.setChecked(
                location
        );


        // =====================================================
        // LANGUAGE
        // =====================================================

        String languageCode =
                preferences.getString(
                        KEY_LANGUAGE,
                        "en"
                );

        tvLanguage.setText(
                getLanguageName(languageCode)
        );


        // =====================================================
        // THEME
        // =====================================================

        String theme =
                preferences.getString(
                        KEY_THEME,
                        "dark"
                );

        tvTheme.setText(
                getThemeName(theme)
        );
    }


    // =========================================================
    // LANGUAGE DIALOG
    // =========================================================

    private void showLanguageDialog() {

        String[] languageNames = {

                "English",

                "தமிழ்",

                "हिन्दी",

                "తెలుగు",

                "മലയാളം"
        };


        String[] languageCodes = {

                "en",

                "ta",

                "hi",

                "te",

                "ml"
        };


        String currentCode =
                preferences.getString(
                        KEY_LANGUAGE,
                        "en"
                );


        int selectedIndex = 0;


        for (int i = 0;
             i < languageCodes.length;
             i++) {

            if (languageCodes[i].equals(
                    currentCode
            )) {

                selectedIndex = i;

                break;
            }
        }


        new AlertDialog.Builder(this)

                .setTitle(
                        getString(
                                R.string.select_language
                        )
                )

                .setSingleChoiceItems(

                        languageNames,

                        selectedIndex,

                        (dialog, which) -> {

                            String selectedCode =
                                    languageCodes[which];

                            changeLanguage(
                                    selectedCode
                            );

                            dialog.dismiss();
                        }
                )

                .setNegativeButton(
                        getString(R.string.cancel),
                        null
                )

                .show();
    }


    // =========================================================
    // CHANGE LANGUAGE
    // =========================================================

    private void changeLanguage(
            String languageCode
    ) {

        preferences.edit()
                .putString(
                        KEY_LANGUAGE,
                        languageCode
                )
                .apply();


        tvLanguage.setText(
                getLanguageName(languageCode)
        );


        Toast.makeText(
                this,
                getString(
                        R.string.language_changed
                ),
                Toast.LENGTH_SHORT
        ).show();
    }


    // =========================================================
    // LANGUAGE NAME
    // =========================================================

    private String getLanguageName(
            String languageCode
    ) {

        switch (languageCode) {

            case "ta":
                return "தமிழ்";

            case "hi":
                return "हिन्दी";

            case "te":
                return "తెలుగు";

            case "ml":
                return "മലയാളം";

            case "en":
            default:
                return "English";
        }
    }


    // =========================================================
    // THEME DIALOG
    // =========================================================

    private void showThemeDialog() {

        String[] themeNames = {

                "System Default",

                "Light",

                "Dark"
        };


        String[] themeCodes = {

                "system",

                "light",

                "dark"
        };


        String currentTheme =
                preferences.getString(
                        KEY_THEME,
                        "dark"
                );


        int selectedIndex = 2;


        for (int i = 0;
             i < themeCodes.length;
             i++) {

            if (themeCodes[i].equals(
                    currentTheme
            )) {

                selectedIndex = i;

                break;
            }
        }


        new AlertDialog.Builder(this)

                .setTitle("Choose Theme")

                .setSingleChoiceItems(

                        themeNames,

                        selectedIndex,

                        (dialog, which) -> {

                            String selectedTheme =
                                    themeCodes[which];

                            changeTheme(
                                    selectedTheme
                            );

                            dialog.dismiss();
                        }
                )

                .setNegativeButton(
                        "Cancel",
                        null
                )

                .show();
    }


    // =========================================================
    // CHANGE THEME
    // =========================================================

    private void changeTheme(
            String theme
    ) {

        preferences.edit()
                .putString(
                        KEY_THEME,
                        theme
                )
                .apply();


        switch (theme) {

            case "light":

                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO
                );

                break;


            case "dark":

                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                );

                break;


            case "system":

            default:

                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                );

                break;
        }


        tvTheme.setText(
                getThemeName(theme)
        );


        Toast.makeText(
                this,
                "Theme changed to "
                        + getThemeName(theme),
                Toast.LENGTH_SHORT
        ).show();
    }


    // =========================================================
    // THEME NAME
    // =========================================================

    private String getThemeName(
            String theme
    ) {

        switch (theme) {

            case "light":
                return "Light";

            case "dark":
                return "Dark";

            case "system":
            default:
                return "System Default";
        }
    }
}