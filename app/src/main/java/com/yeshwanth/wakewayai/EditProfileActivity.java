package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView btnBack;

    private EditText etName;
    private EditText etEmail;
    private EditText etPhone;

    private Button btnSave;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_profile);

        // ==========================================
        // FIREBASE
        // ==========================================

        mAuth = FirebaseAuth.getInstance();

        // ==========================================
        // FIND VIEWS
        // ==========================================

        btnBack = findViewById(R.id.btn_back);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);

        btnSave = findViewById(R.id.btn_save);

        // ==========================================
        // LOAD CURRENT USER
        // ==========================================

        loadCurrentUser();

        // ==========================================
        // BACK BUTTON
        // ==========================================

        btnBack.setOnClickListener(v -> finish());

        // ==========================================
        // SAVE BUTTON
        // ==========================================

        btnSave.setOnClickListener(v -> saveProfile());
    }

    // =========================================================
    // LOAD CURRENT USER
    // =========================================================

    private void loadCurrentUser() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {

            Toast.makeText(
                    this,
                    "User is not signed in",
                    Toast.LENGTH_LONG
            ).show();

            finish();

            return;
        }

        // ==========================================
        // NAME
        // ==========================================

        String name = user.getDisplayName();

        if (name != null && !name.trim().isEmpty()) {

            etName.setText(name);

        } else {

            etName.setText("");
        }

        // ==========================================
        // EMAIL
        // ==========================================

        String email = user.getEmail();

        if (email != null && !email.trim().isEmpty()) {

            etEmail.setText(email);

        } else {

            etEmail.setText("");
        }

        // Email is managed by Firebase Authentication

        etEmail.setEnabled(false);

        // ==========================================
        // PHONE
        // ==========================================

        String phone = user.getPhoneNumber();

        if (phone != null && !phone.trim().isEmpty()) {

            etPhone.setText(phone);

        } else {

            etPhone.setText("");
        }
    }

    // =========================================================
    // SAVE PROFILE
    // =========================================================

    private void saveProfile() {

        String name =
                etName.getText()
                        .toString()
                        .trim();

        String phone =
                etPhone.getText()
                        .toString()
                        .trim();

        // ==========================================
        // VALIDATE NAME
        // ==========================================

        if (TextUtils.isEmpty(name)) {

            etName.setError(
                    "Enter your name"
            );

            etName.requestFocus();

            return;
        }

        if (name.length() < 2) {

            etName.setError(
                    "Name must contain at least 2 characters"
            );

            etName.requestFocus();

            return;
        }

        // ==========================================
        // VALIDATE PHONE
        // ==========================================

        if (!TextUtils.isEmpty(phone)
                && phone.length() < 10) {

            etPhone.setError(
                    "Enter a valid phone number"
            );

            etPhone.requestFocus();

            return;
        }

        // ==========================================
        // GET FIREBASE USER
        // ==========================================

        FirebaseUser user =
                mAuth.getCurrentUser();

        if (user == null) {

            Toast.makeText(
                    this,
                    "Your login session has expired. Please login again.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // ==========================================
        // SHOW SAVING
        // ==========================================

        btnSave.setEnabled(false);
        btnSave.setText("Saving...");

        // ==========================================
        // UPDATE FIREBASE DISPLAY NAME
        // ==========================================

        UserProfileChangeRequest profileUpdates =
                new UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build();

        user.updateProfile(profileUpdates)
                .addOnCompleteListener(
                        this,
                        task -> {

                            if (task.isSuccessful()) {

                                // ==================================
                                // SUCCESS
                                // ==================================

                                Toast.makeText(
                                        EditProfileActivity.this,
                                        "Profile updated successfully",
                                        Toast.LENGTH_SHORT
                                ).show();

                                // Return to Profile page

                                finish();

                            } else {

                                // ==================================
                                // ERROR
                                // ==================================

                                btnSave.setEnabled(true);

                                btnSave.setText("Save Changes");

                                String errorMessage =
                                        "Unable to update profile";

                                if (task.getException() != null) {

                                    errorMessage =
                                            task.getException()
                                                    .getMessage();
                                }

                                Toast.makeText(
                                        EditProfileActivity.this,
                                        errorMessage,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        });
    }
}