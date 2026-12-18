package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class NotificationsActivity extends AppCompatActivity {

    // =========================================================
    // UI
    // =========================================================

    private LinearLayout notificationContainer;

    private TextView tvNoNotifications;

    private TextView btnBackNotifications;

    private Button btnMarkAllRead;

    private Button btnClearAll;


    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_notifications
        );


        // =====================================================
        // FIND VIEWS
        // =====================================================

        notificationContainer =
                findViewById(
                        R.id.notification_container
                );

        tvNoNotifications =
                findViewById(
                        R.id.tv_no_notifications
                );

        btnMarkAllRead =
                findViewById(
                        R.id.btn_mark_all_read
                );

        btnClearAll =
                findViewById(
                        R.id.btn_clear_all
                );

        btnBackNotifications =
                findViewById(
                        R.id.btn_back_notifications
                );


        // =====================================================
        // BACK BUTTON
        // =====================================================

        if (btnBackNotifications != null) {

            btnBackNotifications.setOnClickListener(
                    v -> finish()
            );
        }


        // =====================================================
        // MARK ALL AS READ
        // =====================================================

        if (btnMarkAllRead != null) {

            btnMarkAllRead.setOnClickListener(v -> {

                WakeWayNotificationManager
                        .markAllAsRead(
                                NotificationsActivity.this
                        );

                loadNotifications();

            });
        }


        // =====================================================
        // CLEAR ALL
        // =====================================================

        if (btnClearAll != null) {

            btnClearAll.setOnClickListener(v -> {

                WakeWayNotificationManager
                        .clearAllNotifications(
                                NotificationsActivity.this
                        );

                loadNotifications();

            });
        }


        // =====================================================
        // LOAD NOTIFICATIONS
        // =====================================================

        loadNotifications();
    }


    // =========================================================
    // LOAD NOTIFICATIONS
    // =========================================================

    private void loadNotifications() {

        if (notificationContainer == null) {
            return;
        }


        // Clear old notification cards

        notificationContainer.removeAllViews();


        // =====================================================
        // GET SAVED NOTIFICATIONS
        // =====================================================

        ArrayList<JSONObject> notifications =
                WakeWayNotificationManager
                        .getNotifications(
                                this
                        );


        // =====================================================
        // NO NOTIFICATIONS
        // =====================================================

        if (notifications == null
                || notifications.isEmpty()) {

            if (tvNoNotifications != null) {

                tvNoNotifications.setVisibility(
                        View.VISIBLE
                );
            }

            if (btnMarkAllRead != null) {

                btnMarkAllRead.setVisibility(
                        View.GONE
                );
            }

            if (btnClearAll != null) {

                btnClearAll.setVisibility(
                        View.GONE
                );
            }

            return;
        }


        // =====================================================
        // NOTIFICATIONS AVAILABLE
        // =====================================================

        if (tvNoNotifications != null) {

            tvNoNotifications.setVisibility(
                    View.GONE
            );
        }

        if (btnMarkAllRead != null) {

            btnMarkAllRead.setVisibility(
                    View.VISIBLE
            );
        }

        if (btnClearAll != null) {

            btnClearAll.setVisibility(
                    View.VISIBLE
            );
        }


        // =====================================================
        // DISPLAY NOTIFICATIONS
        // =====================================================

        for (JSONObject notification :
                notifications) {

            addNotificationCard(
                    notification
            );
        }
    }


    // =========================================================
    // ADD NOTIFICATION CARD
    // =========================================================

    private void addNotificationCard(
            JSONObject notification
    ) {

        if (notificationContainer == null) {
            return;
        }


        // =====================================================
        // CREATE TEXT VIEW
        // =====================================================

        TextView card =
                new TextView(this);


        // =====================================================
        // GET DATA
        // =====================================================

        String title =
                notification.optString(
                        "title",
                        "WakeWay AI"
                );


        String message =
                notification.optString(
                        "message",
                        ""
                );


        long time =
                notification.optLong(
                        "time",
                        System.currentTimeMillis()
                );


        boolean read =
                notification.optBoolean(
                        "read",
                        false
                );


        // =====================================================
        // FORMAT TIME
        // =====================================================

        String formattedTime =
                new SimpleDateFormat(
                        "dd MMM yyyy • hh:mm a",
                        Locale.getDefault()
                ).format(
                        new Date(time)
                );


        // =====================================================
        // NOTIFICATION TEXT
        // =====================================================

        String text =
                "🔔  "
                        + title
                        + "\n\n"
                        + message
                        + "\n\n"
                        + formattedTime;


        card.setText(text);


        card.setTextSize(
                14
        );


        card.setTextColor(
                getResources().getColor(
                        R.color.text_primary
                )
        );


        // =====================================================
        // PADDING
        // =====================================================

        card.setPadding(
                20,
                20,
                20,
                20
        );


        // =====================================================
        // LAYOUT PARAMETERS
        // =====================================================

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );


        params.setMargins(
                0,
                0,
                0,
                14
        );


        card.setLayoutParams(
                params
        );


        // =====================================================
        // CARD BACKGROUND
        // =====================================================

        card.setBackgroundResource(
                R.drawable.bg_quick_card
        );


        // =====================================================
        // UNREAD NOTIFICATION
        // =====================================================

        if (!read) {

            card.setAlpha(
                    1.0f
            );

        } else {

            card.setAlpha(
                    0.65f
            );
        }


        // =====================================================
        // ADD TO CONTAINER
        // =====================================================

        notificationContainer.addView(
                card
        );
    }


    // =========================================================
    // REFRESH WHEN RETURNING
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();


        if (notificationContainer != null) {

            loadNotifications();
        }
    }
}