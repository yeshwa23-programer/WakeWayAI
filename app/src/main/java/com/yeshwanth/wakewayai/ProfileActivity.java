package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private TextView btnBack;

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvAccountEmail;
    private TextView tvAccountType;

    private Button btnEditProfile;
    private Button btnLogout;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        // ==========================================
        // FIREBASE
        // ==========================================

        mAuth = FirebaseAuth.getInstance();

        // ==========================================
        // FIND VIEWS
        // ==========================================

        btnBack = findViewById(R.id.btn_back);

        tvProfileName =
                findViewById(R.id.tv_profile_name);

        tvProfileEmail =
                findViewById(R.id.tv_profile_email);

        tvAccountEmail =
                findViewById(R.id.tv_account_email);

        tvAccountType =
                findViewById(R.id.tv_account_type);

        btnEditProfile =
                findViewById(R.id.btn_edit_profile);

        btnLogout =
                findViewById(R.id.btn_logout);

        // ==========================================
        // LOAD USER
        // ==========================================

        loadUserProfile();

        // ==========================================
        // BACK
        // ==========================================

        btnBack.setOnClickListener(v -> finish());

        // ==========================================
        // EDIT PROFILE
        // ==========================================

        btnEditProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ProfileActivity.this,
                    EditProfileActivity.class
            );

            startActivity(intent);
        });

        // ==========================================
        // LOGOUT
        // ==========================================

        btnLogout.setOnClickListener(v -> logoutUser());
    }

    // =========================================================
    // LOAD USER PROFILE
    // =========================================================

    private void loadUserProfile() {

        FirebaseUser user =
                mAuth.getCurrentUser();

        if (user == null) {

            tvProfileName.setText("Guest User");

            tvProfileEmail.setText("Not signed in");

            tvAccountEmail.setText("Not signed in");

            tvAccountType.setText("Guest");

            return;
        }

        // ==========================================
        // NAME
        // ==========================================

        String name =
                user.getDisplayName();

        if (name != null && !name.trim().isEmpty()) {

            tvProfileName.setText(name);

        } else {

            tvProfileName.setText("WakeWay User");
        }

        // ==========================================
        // EMAIL
        // ==========================================

        String email =
                user.getEmail();

        if (email != null && !email.trim().isEmpty()) {

            tvProfileEmail.setText(email);

            tvAccountEmail.setText(email);

        } else {

            tvProfileEmail.setText("Email not available");

            tvAccountEmail.setText("Email not available");
        }

        // ==========================================
        // ACCOUNT TYPE
        // ==========================================

        tvAccountType.setText("WakeWay AI User");
    }

    // =========================================================
    // REFRESH WHEN RETURNING FROM EDIT PROFILE
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();

        loadUserProfile();
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    private void logoutUser() {

        mAuth.signOut();

        Toast.makeText(
                this,
                "Logged out successfully",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent =
                new Intent(
                        ProfileActivity.this,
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