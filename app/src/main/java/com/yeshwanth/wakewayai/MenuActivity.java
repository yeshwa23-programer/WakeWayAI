package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class MenuActivity extends AppCompatActivity {

    // =========================================================
    // MENU ITEMS
    // =========================================================

    private LinearLayout menuProfile;
    private LinearLayout menuSettings;
    private LinearLayout menuAbout;
    private LinearLayout menuLogout;

    private TextView btnBack;

    // =========================================================
    // FIREBASE
    // =========================================================

    private FirebaseAuth mAuth;

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_more_menu);

        // =====================================================
        // FIREBASE
        // =====================================================

        mAuth = FirebaseAuth.getInstance();

        // =====================================================
        // FIND VIEWS
        // =====================================================

        btnBack = findViewById(R.id.btn_back);

        menuProfile = findViewById(R.id.menu_profile);

        menuSettings = findViewById(R.id.menu_settings);

        menuAbout = findViewById(R.id.menu_about);

        menuLogout = findViewById(R.id.menu_logout);

        // =====================================================
        // BACK
        // =====================================================

        if (btnBack != null) {

            btnBack.setOnClickListener(v -> finish());
        }

        // =====================================================
        // PROFILE
        // =====================================================

        if (menuProfile != null) {

            menuProfile.setOnClickListener(v -> {

                Intent intent = new Intent(
                        MenuActivity.this,
                        ProfileActivity.class
                );

                startActivity(intent);
            });
        }

        // =====================================================
        // SETTINGS
        // =====================================================

        if (menuSettings != null) {

            menuSettings.setOnClickListener(v -> {

                Intent intent = new Intent(
                        MenuActivity.this,
                        SettingsActivity.class
                );

                startActivity(intent);
            });
        }

        // =====================================================
        // ABOUT US
        // =====================================================

        if (menuAbout != null) {

            menuAbout.setOnClickListener(v -> {

                Toast.makeText(
                        MenuActivity.this,
                        "WakeWay AI\nYour Intelligent Travel Companion",
                        Toast.LENGTH_LONG
                ).show();
            });
        }

        // =====================================================
        // LOGOUT
        // =====================================================

        if (menuLogout != null) {

            menuLogout.setOnClickListener(v -> logoutUser());
        }
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    private void logoutUser() {

        mAuth.signOut();

        Toast.makeText(
                MenuActivity.this,
                "Logged out successfully",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent = new Intent(
                MenuActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }
}