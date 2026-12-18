package com.yeshwanth.wakewayai;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

public class WakeWayNotification {

    // =========================================================
    // CONSTANTS
    // =========================================================

    private static final String CHANNEL_ID =
            "wakeway_ai_notifications";

    private static final String CHANNEL_NAME =
            "WakeWay AI Notifications";

    private static final int BASE_NOTIFICATION_ID = 5000;

    // =========================================================
    // CREATE CHANNEL
    // =========================================================

    public static void createChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            CHANNEL_NAME,
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "WakeWay AI travel notifications"
            );

            channel.enableVibration(true);
            channel.setShowBadge(true);

            NotificationManager manager =
                    (NotificationManager)
                            context.getSystemService(
                                    Context.NOTIFICATION_SERVICE
                            );

            if (manager != null) {

                manager.createNotificationChannel(channel);
            }
        }
    }

    // =========================================================
    // SHOW NOTIFICATION
    // =========================================================

    public static void show(
            Context context,
            String title,
            String message
    ) {

        createChannel(context);

        // Android 13+ permission
        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU) {

            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                return;
            }
        }

        Intent intent =
                new Intent(
                        context,
                        NotificationsActivity.class
                );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        BASE_NOTIFICATION_ID,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat
                                        .BigTextStyle()
                                        .bigText(message)
                        )
                        .setContentIntent(pendingIntent)
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setAutoCancel(true)
                        .setDefaults(
                                android.app.Notification.DEFAULT_ALL
                        );

        NotificationManager manager =
                (NotificationManager)
                        context.getSystemService(
                                Context.NOTIFICATION_SERVICE
                        );

        if (manager != null) {

            manager.notify(
                    BASE_NOTIFICATION_ID
                            + (int) (System.currentTimeMillis()
                            % 1000),
                    builder.build()
            );
        }
    }
}