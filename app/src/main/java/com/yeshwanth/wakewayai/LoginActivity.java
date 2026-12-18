package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    // =========================================================
    // UI
    // =========================================================

    private EditText etEmail;
    private EditText etPassword;

    private Button btnSignIn;
    private Button btnGoogle;

    private TextView tvForgotPassword;
    private TextView tvCreateAccount;
    private TextView tvGuest;

    // =========================================================
    // FIREBASE
    // =========================================================

    private FirebaseAuth mAuth;

    // =========================================================
    // GOOGLE
    // =========================================================

    private GoogleSignInClient googleSignInClient;

    // =========================================================
    // GOOGLE RESULT LAUNCHER
    // =========================================================

    private final ActivityResultLauncher<Intent> googleLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        resetGoogleButton();

                        if (result.getData() == null) {

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Google sign-in cancelled",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        Task<GoogleSignInAccount> task =
                                GoogleSignIn.getSignedInAccountFromIntent(
                                        result.getData()
                                );

                        handleGoogleResult(task);
                    }
            );

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        // Firebase
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI
        initViews();

        // Setup Google
        setupGoogleSignIn();

        // Setup buttons
        setupClickListeners();
    }

    // =========================================================
    // INITIALIZE UI
    // =========================================================

    private void initViews() {

        etEmail = findViewById(R.id.et_email);

        etPassword = findViewById(R.id.et_password);

        btnSignIn = findViewById(R.id.btn_sign_in);

        btnGoogle = findViewById(R.id.btn_google);

        tvForgotPassword =
                findViewById(R.id.tv_forgot_password);

        tvCreateAccount =
                findViewById(R.id.tv_create_account);

        tvGuest =
                findViewById(R.id.tv_guest);
    }

    // =========================================================
    // CLICK LISTENERS
    // =========================================================

    private void setupClickListeners() {

        // -----------------------------------------------------
        // EMAIL LOGIN
        // -----------------------------------------------------

        btnSignIn.setOnClickListener(v -> {

            loginWithEmailPassword();

        });

        // -----------------------------------------------------
        // GOOGLE LOGIN
        // -----------------------------------------------------

        btnGoogle.setOnClickListener(v -> {

            startGoogleSignIn();

        });

        // -----------------------------------------------------
        // FORGOT PASSWORD
        // -----------------------------------------------------

        tvForgotPassword.setOnClickListener(v -> {

            resetPassword();

        });

        // -----------------------------------------------------
        // CREATE ACCOUNT
        // -----------------------------------------------------

        tvCreateAccount.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            LoginActivity.this,
                            RegisterActivity.class
                    );

            startActivity(intent);

        });

        // -----------------------------------------------------
        // GUEST
        // -----------------------------------------------------

        tvGuest.setOnClickListener(v -> {

            Toast.makeText(
                    LoginActivity.this,
                    "Continuing as Guest",
                    Toast.LENGTH_SHORT
            ).show();

            openMainActivity();

        });
    }

    // =========================================================
    // EMAIL / PASSWORD LOGIN
    // =========================================================

    private void loginWithEmailPassword() {

        String email =
                etEmail.getText()
                        .toString()
                        .trim();

        String password =
                etPassword.getText()
                        .toString()
                        .trim();

        // Email validation
        if (TextUtils.isEmpty(email)) {

            etEmail.setError(
                    "Enter your email"
            );

            etEmail.requestFocus();

            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            etEmail.setError(
                    "Enter a valid email"
            );

            etEmail.requestFocus();

            return;
        }

        // Password validation
        if (TextUtils.isEmpty(password)) {

            etPassword.setError(
                    "Enter your password"
            );

            etPassword.requestFocus();

            return;
        }

        // Disable button
        btnSignIn.setEnabled(false);

        btnSignIn.setText(
                "Signing in..."
        );

        // Firebase login
        mAuth.signInWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(
                        this,
                        task -> {

                            btnSignIn.setEnabled(true);

                            btnSignIn.setText(
                                    "Sign In"
                            );

                            if (task.isSuccessful()) {

                                addLoginNotification(
                                        "Login Successful",
                                        "You logged in successfully. Welcome back to WakeWay AI!"
                                );

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Login successful",
                                        Toast.LENGTH_SHORT
                                ).show();

                                openMainActivity();

                            } else {

                                String message =
                                        "Login failed";

                                if (task.getException() != null) {

                                    message =
                                            task.getException()
                                                    .getMessage();
                                }

                                Toast.makeText(
                                        LoginActivity.this,
                                        message,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
    }

    // =========================================================
    // GOOGLE SIGN-IN SETUP
    // =========================================================

    private void setupGoogleSignIn() {

        try {

            String webClientId =
                    getString(
                            R.string.default_web_client_id
                    );

            GoogleSignInOptions gso =
                    new GoogleSignInOptions.Builder(
                            GoogleSignInOptions.DEFAULT_SIGN_IN
                    )
                            .requestIdToken(
                                    webClientId
                            )
                            .requestEmail()
                            .build();

            googleSignInClient =
                    GoogleSignIn.getClient(
                            this,
                            gso
                    );

        } catch (Exception e) {

            Log.e(
                    TAG,
                    "Google Sign-In setup failed",
                    e
            );

            googleSignInClient = null;
        }
    }

    // =========================================================
    // START GOOGLE SIGN-IN
    // =========================================================

    private void startGoogleSignIn() {

        if (googleSignInClient == null) {

            Toast.makeText(
                    this,
                    "Google Sign-In is not configured",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        btnGoogle.setEnabled(false);

        btnGoogle.setText(
                "Opening Google..."
        );

        googleSignInClient
                .signOut()
                .addOnCompleteListener(
                        this,
                        task -> {

                            try {

                                Intent signInIntent =
                                        googleSignInClient
                                                .getSignInIntent();

                                googleLauncher.launch(
                                        signInIntent
                                );

                            } catch (Exception e) {

                                resetGoogleButton();

                                Log.e(
                                        TAG,
                                        "Unable to launch Google Sign-In",
                                        e
                                );

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Unable to open Google Sign-In",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
    }

    // =========================================================
    // HANDLE GOOGLE RESULT
    // =========================================================

    private void handleGoogleResult(
            Task<GoogleSignInAccount> task
    ) {

        try {

            GoogleSignInAccount account =
                    task.getResult(
                            ApiException.class
                    );

            if (account == null) {

                Toast.makeText(
                        this,
                        "Google account not found",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            String email =
                    account.getEmail();

            String displayName =
                    account.getDisplayName();

            String idToken =
                    account.getIdToken();

            if (idToken == null
                    || idToken.trim().isEmpty()) {

                Toast.makeText(
                        this,
                        "Google ID token not found",
                        Toast.LENGTH_LONG
                ).show();

                Log.e(
                        TAG,
                        "Google ID token is null"
                );

                return;
            }

            Log.d(
                    TAG,
                    "Google account selected: "
                            + email
            );

            firebaseAuthWithGoogle(
                    idToken,
                    displayName,
                    email
            );

        } catch (ApiException e) {

            Log.e(
                    TAG,
                    "Google Sign-In failed. Code: "
                            + e.getStatusCode(),
                    e
            );

            Toast.makeText(
                    this,
                    "Google sign-in failed. Error code: "
                            + e.getStatusCode(),
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Log.e(
                    TAG,
                    "Google login error",
                    e
            );

            Toast.makeText(
                    this,
                    "Unable to complete Google sign-in",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // =========================================================
    // FIREBASE GOOGLE AUTH
    // =========================================================

    private void firebaseAuthWithGoogle(
            String idToken,
            String displayName,
            String email
    ) {

        AuthCredential credential =
                GoogleAuthProvider.getCredential(
                        idToken,
                        null
                );

        mAuth.signInWithCredential(
                        credential
                )
                .addOnCompleteListener(
                        this,
                        task -> {

                            if (task.isSuccessful()) {

                                FirebaseUser user =
                                        mAuth.getCurrentUser();

                                String name =
                                        displayName;

                                if (TextUtils.isEmpty(name)
                                        && user != null
                                        && !TextUtils.isEmpty(
                                        user.getDisplayName()
                                )) {

                                    name =
                                            user.getDisplayName();
                                }

                                if (TextUtils.isEmpty(name)) {

                                    name = "User";
                                }

                                String notificationMessage;

                                if (!TextUtils.isEmpty(email)) {

                                    notificationMessage =
                                            "Welcome "
                                                    + name
                                                    + ". You logged in successfully with Google using "
                                                    + email
                                                    + ".";

                                } else {

                                    notificationMessage =
                                            "Welcome "
                                                    + name
                                                    + ". You logged in successfully with Google.";
                                }

                                addLoginNotification(
                                        "Google Login Successful",
                                        notificationMessage
                                );

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Google login successful",
                                        Toast.LENGTH_SHORT
                                ).show();

                                openMainActivity();

                            } else {

                                String message =
                                        "Google authentication failed";

                                if (task.getException() != null) {

                                    message =
                                            task.getException()
                                                    .getMessage();
                                }

                                Log.e(
                                        TAG,
                                        "Firebase Google authentication failed",
                                        task.getException()
                                );

                                Toast.makeText(
                                        LoginActivity.this,
                                        message,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
    }

    // =========================================================
    // FORGOT PASSWORD
    // =========================================================

    private void resetPassword() {

        String email =
                etEmail.getText()
                        .toString()
                        .trim();

        // -----------------------------------------------------
        // EMPTY EMAIL
        // -----------------------------------------------------

        if (TextUtils.isEmpty(email)) {

            etEmail.setError(
                    "Enter your email first"
            );

            etEmail.requestFocus();

            Toast.makeText(
                    LoginActivity.this,
                    "Please enter your registered email address",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // -----------------------------------------------------
        // EMAIL FORMAT
        // -----------------------------------------------------

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            etEmail.setError(
                    "Enter a valid email"
            );

            etEmail.requestFocus();

            Toast.makeText(
                    LoginActivity.this,
                    "Please enter a valid email address",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // -----------------------------------------------------
        // DISABLE FORGOT PASSWORD
        // -----------------------------------------------------

        tvForgotPassword.setEnabled(false);

        tvForgotPassword.setText(
                "Sending..."
        );

        Toast.makeText(
                LoginActivity.this,
                "Sending password reset email...",
                Toast.LENGTH_SHORT
        ).show();

        // -----------------------------------------------------
        // FIREBASE PASSWORD RESET
        // -----------------------------------------------------

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(
                        this,
                        task -> {

                            // Enable again
                            tvForgotPassword.setEnabled(true);

                            tvForgotPassword.setText(
                                    "Forgot Password?"
                            );

                            // -------------------------------------------------
                            // SUCCESS
                            // -------------------------------------------------

                            if (task.isSuccessful()) {

                                Log.d(
                                        TAG,
                                        "Password reset email sent to: "
                                                + email
                                );

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Password reset email sent to "
                                                + email
                                                + ". Please check your Inbox and Spam folder.",
                                        Toast.LENGTH_LONG
                                ).show();

                            }

                            // -------------------------------------------------
                            // ERROR
                            // -------------------------------------------------

                            else {

                                String errorMessage =
                                        "Unable to send password reset email.";

                                if (task.getException() != null) {

                                    errorMessage =
                                            task.getException()
                                                    .getMessage();

                                    Log.e(
                                            TAG,
                                            "Password reset failed",
                                            task.getException()
                                    );
                                }

                                Toast.makeText(
                                        LoginActivity.this,
                                        errorMessage,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );
    }

    // =========================================================
    // LOGIN NOTIFICATION
    // =========================================================

    private void addLoginNotification(
            String title,
            String message
    ) {

        try {

            WakeWayNotificationManager.addNotification(                    this,
                    title,
                    message
            );

        } catch (Exception e) {

            Log.e(
                    TAG,
                    "Could not create login notification",
                    e
            );
        }
    }

    // =========================================================
    // RESET GOOGLE BUTTON
    // =========================================================

    private void resetGoogleButton() {

        if (btnGoogle != null) {

            btnGoogle.setEnabled(true);

            btnGoogle.setText(
                    "Continue with Google"
            );
        }
    }

    // =========================================================
    // OPEN MAIN ACTIVITY
    // =========================================================

    private void openMainActivity() {

        Intent intent =
                new Intent(
                        LoginActivity.this,
                        MainActivity.class
                );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }

    // =========================================================
    // ON START
    // =========================================================

    @Override
    protected void onStart() {

        super.onStart();

        /*
         * We intentionally do not automatically redirect
         * an existing Firebase user here.
         */
    }
}