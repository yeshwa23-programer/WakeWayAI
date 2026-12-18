package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class MainActivity extends AppCompatActivity {

    // =========================================================
    // NOTIFICATION
    // =========================================================

    private static final String CHANNEL_ID =
            "wakeway_ai_channel";

    private static final int NOTIFICATION_ID = 1001;

    private static final int NOTIFICATION_PERMISSION_REQUEST = 2001;


    // =========================================================
    // HEADER
    // =========================================================

    private TextView btnMenu;
    private TextView btnNotifications;


    // =========================================================
    // MENU
    // =========================================================

    private LinearLayout menuPanel;

    private TextView menuProfile;
    private TextView menuSettings;
    private TextView menuAbout;
    private TextView menuLogout;
    private TextView menuClose;


    // =========================================================
    // QUICK ACTIONS
    // =========================================================

    private LinearLayout btnAiChat;
    private LinearLayout btnDestination;
    private LinearLayout btnTransport;
    private LinearLayout btnNearby;
    private LinearLayout btnSafety;


    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Initialize views
        initViews();

        // Create notification channel
        createNotificationChannel();

        // Request notification permission
        requestNotificationPermission();

        // Setup click listeners
        setupClickListeners();
    }


    // =========================================================
    // INITIALIZE VIEWS
    // =========================================================

    private void initViews() {

        // -----------------------------------------------------
        // HEADER
        // -----------------------------------------------------

        btnMenu =
                findViewById(R.id.btn_menu);

        btnNotifications =
                findViewById(R.id.btn_notifications);


        // -----------------------------------------------------
        // QUICK ACTIONS
        // -----------------------------------------------------

        btnAiChat =
                findViewById(R.id.btn_ai_chat);

        btnDestination =
                findViewById(R.id.btn_destination);

        btnTransport =
                findViewById(R.id.btn_transport);

        btnNearby =
                findViewById(R.id.btn_nearby);

        btnSafety =
                findViewById(R.id.btn_safety);


        // -----------------------------------------------------
        // MENU
        // -----------------------------------------------------

        menuPanel =
                findViewById(R.id.menu_panel);

        menuProfile =
                findViewById(R.id.menu_profile);

        menuSettings =
                findViewById(R.id.menu_settings);

        menuAbout =
                findViewById(R.id.menu_about);

        menuLogout =
                findViewById(R.id.menu_logout);

        menuClose =
                findViewById(R.id.menu_close);
    }


    // =========================================================
    // CLICK LISTENERS
    // =========================================================

    private void setupClickListeners() {


        // =====================================================
        // LEFT MENU
        // =====================================================

        if (btnMenu != null) {

            btnMenu.setOnClickListener(v -> {

                openMenu();

            });
        }


        // =====================================================
        // CLOSE MENU
        // =====================================================

        if (menuClose != null) {

            menuClose.setOnClickListener(v -> {

                closeMenu();

            });
        }


        // =====================================================
        // PROFILE
        // =====================================================

        if (menuProfile != null) {

            menuProfile.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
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

                Intent intent =
                        new Intent(
                                MainActivity.this,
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

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                AboutUsActivity.class
                        );

                startActivity(intent);

            });
        }


        // =====================================================
        // LOGOUT
        // =====================================================

        if (menuLogout != null) {

            menuLogout.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                LoginActivity.class
                        );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                startActivity(intent);

                finish();

            });
        }


        // =====================================================
        // NOTIFICATION BELL
        // =====================================================

        if (btnNotifications != null) {

            btnNotifications.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                NotificationsActivity.class
                        );

                startActivity(intent);

            });
        }


        // =====================================================
        // AI CHAT
        // =====================================================

        if (btnAiChat != null) {

            btnAiChat.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                ChatActivity.class
                        );

                startActivity(intent);

            });
        }


        // =====================================================
        // DESTINATION
        // =====================================================

        if (btnDestination != null) {

            btnDestination.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                DestinationActivity.class
                        );

                startActivity(intent);

            });
        }


        // =====================================================
        // TRANSPORT
        // =====================================================

        if (btnTransport != null) {

            btnTransport.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                TransportActivity.class
                        );

                startActivity(intent);

            });
        }


        // =====================================================
        // NEARBY
        // =====================================================

        if (btnNearby != null) {

            btnNearby.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                NearbyActivity.class
                        );

                startActivity(intent);

            });
        }


        // =====================================================
        // SAFETY
        // =====================================================

        if (btnSafety != null) {

            btnSafety.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                MainActivity.this,
                                SafetyActivity.class
                        );

                startActivity(intent);

            });
        }
    }


    // =========================================================
    // OPEN MENU
    // =========================================================

    private void openMenu() {

        if (menuPanel != null) {

            menuPanel.setVisibility(
                    View.VISIBLE
            );
        }
    }


    // =========================================================
    // CLOSE MENU
    // =========================================================

    private void closeMenu() {

        if (menuPanel != null) {

            menuPanel.setVisibility(
                    View.GONE
            );
        }
    }


    // =========================================================
    // NOTIFICATION CHANNEL
    // =========================================================

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            CharSequence name =
                    "WakeWay AI";

            String description =
                    "WakeWay AI travel assistant notifications";

            int importance =
                    NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            name,
                            importance
                    );

            channel.setDescription(description);

            channel.enableVibration(true);

            channel.setShowBadge(true);

            NotificationManager notificationManager =
                    getSystemService(
                            NotificationManager.class
                    );

            if (notificationManager != null) {

                notificationManager
                        .createNotificationChannel(channel);
            }
        }
    }


    // =========================================================
    // NOTIFICATION PERMISSION
    // =========================================================

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        NOTIFICATION_PERMISSION_REQUEST
                );
            }
        }
    }


    // =========================================================
    // TEST NOTIFICATION
    // =========================================================

    private void sendAiNotification() {

        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(
                        this,
                        "Please allow notification permission",
                        Toast.LENGTH_SHORT
                ).show();

                requestNotificationPermission();

                return;
            }
        }


        Intent intent =
                new Intent(
                        this,
                        NotificationsActivity.class
                );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );


        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );


        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        this,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle(
                                "WakeWay AI"
                        )
                        .setContentText(
                                "Your AI travel assistant is ready."
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setAutoCancel(true)
                        .setContentIntent(
                                pendingIntent
                        );


        NotificationManagerCompat
                notificationManager =
                NotificationManagerCompat.from(this);


        notificationManager.notify(
                NOTIFICATION_ID,
                builder.build()
        );
    }


    // =========================================================
    // PERMISSION RESULT
    // =========================================================

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );


        if (requestCode ==
                NOTIFICATION_PERMISSION_REQUEST) {

            if (grantResults.length > 0
                    && grantResults[0] ==
                    PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(
                        this,
                        "Notifications enabled",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        this,
                        "Notification permission denied",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
}