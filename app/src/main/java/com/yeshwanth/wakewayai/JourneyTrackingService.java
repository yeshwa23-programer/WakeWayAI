package com.yeshwanth.wakewayai;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.Locale;

public class JourneyTrackingService extends Service {

    // =========================================================
    // ACTIONS
    // =========================================================

    public static final String ACTION_START_JOURNEY =
            "com.yeshwanth.wakewayai.START_JOURNEY";

    public static final String ACTION_STOP_JOURNEY =
            "com.yeshwanth.wakewayai.STOP_JOURNEY";

    // =========================================================
    // EXTRAS
    // =========================================================

    public static final String EXTRA_DESTINATION_LAT =
            "destination_lat";

    public static final String EXTRA_DESTINATION_LNG =
            "destination_lng";

    public static final String EXTRA_ALERT_DISTANCE =
            "alert_distance";

    // =========================================================
    // NOTIFICATION
    // =========================================================

    private static final String CHANNEL_ID =
            "wakeway_journey_channel";

    private static final int NOTIFICATION_ID = 2001;

    private static final int PROXIMITY_NOTIFICATION_ID = 2002;

    private static final int DESTINATION_NOTIFICATION_ID = 2003;

    // =========================================================
    // LOCATION
    // =========================================================

    private FusedLocationProviderClient fusedLocationClient;

    private LocationCallback locationCallback;

    private LocationRequest locationRequest;

    // =========================================================
    // DESTINATION
    // =========================================================

    private double destinationLatitude = 0.0;

    private double destinationLongitude = 0.0;

    private int alertDistanceMeters = 500;

    // =========================================================
    // STATE
    // =========================================================

    private boolean journeyActive = false;

    private boolean alertShown = false;

    private boolean destinationReached = false;

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    public void onCreate() {

        super.onCreate();

        fusedLocationClient =
                LocationServices
                        .getFusedLocationProviderClient(this);

        createNotificationChannel();

        createLocationRequest();

        createLocationCallback();
    }

    // =========================================================
    // ON START COMMAND
    // =========================================================

    @Override
    public int onStartCommand(
            Intent intent,
            int flags,
            int startId
    ) {

        if (intent == null) {

            return START_NOT_STICKY;
        }

        String action = intent.getAction();

        // -----------------------------------------------------
        // START JOURNEY
        // -----------------------------------------------------

        if (ACTION_START_JOURNEY.equals(action)) {

            destinationLatitude =
                    intent.getDoubleExtra(
                            EXTRA_DESTINATION_LAT,
                            0.0
                    );

            destinationLongitude =
                    intent.getDoubleExtra(
                            EXTRA_DESTINATION_LNG,
                            0.0
                    );

            alertDistanceMeters =
                    intent.getIntExtra(
                            EXTRA_ALERT_DISTANCE,
                            500
                    );

            startJourneyTracking();
        }

        // -----------------------------------------------------
        // STOP JOURNEY
        // -----------------------------------------------------

        else if (ACTION_STOP_JOURNEY.equals(action)) {

            stopJourneyTracking();
        }

        return START_STICKY;
    }

    // =========================================================
    // START JOURNEY
    // =========================================================

    private void startJourneyTracking() {

        // -----------------------------------------------------
        // Check destination
        // -----------------------------------------------------

        if (destinationLatitude == 0.0
                && destinationLongitude == 0.0) {

            stopSelf();

            return;
        }

        journeyActive = true;

        alertShown = false;

        destinationReached = false;

        // -----------------------------------------------------
        // START FOREGROUND SERVICE IMMEDIATELY
        // -----------------------------------------------------

        Notification notification =
                createTrackingNotification(
                        "WakeWay AI is tracking your journey"
                );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            startForeground(
                    NOTIFICATION_ID,
                    notification,
                    android.content.pm.ServiceInfo
                            .FOREGROUND_SERVICE_TYPE_LOCATION
            );

        } else {

            startForeground(
                    NOTIFICATION_ID,
                    notification
            );
        }

        // -----------------------------------------------------
        // LOCATION PERMISSION
        // -----------------------------------------------------

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
                &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {

            updateNotification(
                    "Location permission is required"
            );

            stopJourneyTracking();

            return;
        }

        // -----------------------------------------------------
        // REQUEST LOCATION
        // -----------------------------------------------------

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                getMainLooper()
        );
    }

    // =========================================================
    // LOCATION REQUEST
    // =========================================================

    private void createLocationRequest() {

        locationRequest =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        5000
                )
                        .setMinUpdateIntervalMillis(3000)
                        .setMinUpdateDistanceMeters(5)
                        .build();
    }

    // =========================================================
    // LOCATION CALLBACK
    // =========================================================

    private void createLocationCallback() {

        locationCallback =
                new LocationCallback() {

                    @Override
                    public void onLocationResult(
                            LocationResult locationResult
                    ) {

                        if (locationResult == null) {
                            return;
                        }

                        for (Location location :
                                locationResult.getLocations()) {

                            processLocation(location);
                        }
                    }
                };
    }

    // =========================================================
    // PROCESS LOCATION
    // =========================================================

    private void processLocation(
            Location currentLocation
    ) {

        if (!journeyActive) {
            return;
        }

        // -----------------------------------------------------
        // Calculate distance
        // -----------------------------------------------------

        float[] distanceResult =
                new float[1];

        Location.distanceBetween(
                currentLocation.getLatitude(),
                currentLocation.getLongitude(),

                destinationLatitude,
                destinationLongitude,

                distanceResult
        );

        float distanceMeters =
                distanceResult[0];

        // -----------------------------------------------------
        // DESTINATION REACHED
        // -----------------------------------------------------

        if (distanceMeters <= 50) {

            if (!destinationReached) {

                destinationReached = true;

                updateNotification(
                        "You have reached your destination!"
                );

                destinationReachedNotification();

                stopJourneyTracking();
            }

            return;
        }

        // -----------------------------------------------------
        // ALERT DISTANCE
        // -----------------------------------------------------

        if (distanceMeters <= alertDistanceMeters) {

            if (!alertShown) {

                alertShown = true;

                String distanceText =
                        formatDistance(distanceMeters);

                updateNotification(
                        "You are "
                                + distanceText
                                + " from your destination"
                );

                proximityNotification(
                        distanceText
                );
            }

            return;
        }

        // -----------------------------------------------------
        // NORMAL TRACKING
        // -----------------------------------------------------

        String distanceText =
                formatDistance(distanceMeters);

        updateNotification(
                distanceText
                        + " remaining"
        );
    }

    // =========================================================
    // FORMAT DISTANCE
    // =========================================================

    private String formatDistance(
            float meters
    ) {

        if (meters < 1000) {

            return Math.round(meters)
                    + " m";
        }

        float kilometers =
                meters / 1000f;

        return String.format(
                Locale.getDefault(),
                "%.2f km",
                kilometers
        );
    }

    // =========================================================
    // PROXIMITY NOTIFICATION
    // =========================================================

    private void proximityNotification(
            String distanceText
    ) {

        NotificationManager manager =
                (NotificationManager)
                        getSystemService(
                                NOTIFICATION_SERVICE
                        );

        if (manager == null) {
            return;
        }

        Notification notification =
                new NotificationCompat.Builder(
                        this,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_map
                        )
                        .setContentTitle(
                                "WakeWay AI Alert"
                        )
                        .setContentText(
                                "You are "
                                        + distanceText
                                        + " from your destination"
                        )
                        .setStyle(
                                new NotificationCompat
                                        .BigTextStyle()
                                        .bigText(
                                                "WakeWay AI: You are "
                                                        + distanceText
                                                        + " from your destination. "
                                                        + "Get ready to get down."
                                        )
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setCategory(
                                NotificationCompat.CATEGORY_ALARM
                        )
                        .setAutoCancel(true)
                        .setDefaults(
                                Notification.DEFAULT_ALL
                        )
                        .build();

        manager.notify(
                PROXIMITY_NOTIFICATION_ID,
                notification
        );
    }

    // =========================================================
    // DESTINATION REACHED NOTIFICATION
    // =========================================================

    private void destinationReachedNotification() {

        NotificationManager manager =
                (NotificationManager)
                        getSystemService(
                                NOTIFICATION_SERVICE
                        );

        if (manager == null) {
            return;
        }

        Notification notification =
                new NotificationCompat.Builder(
                        this,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_map
                        )
                        .setContentTitle(
                                "WakeWay AI"
                        )
                        .setContentText(
                                "You have reached your destination!"
                        )
                        .setStyle(
                                new NotificationCompat
                                        .BigTextStyle()
                                        .bigText(
                                                "WakeWay AI: You have reached "
                                                        + "your destination."
                                        )
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setCategory(
                                NotificationCompat.CATEGORY_ALARM
                        )
                        .setAutoCancel(true)
                        .setDefaults(
                                Notification.DEFAULT_ALL
                        )
                        .build();

        manager.notify(
                DESTINATION_NOTIFICATION_ID,
                notification
        );
    }

    // =========================================================
    // NOTIFICATION CHANNEL
    // =========================================================

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "WakeWay Journey Tracking",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "WakeWay AI journey and destination alerts"
            );

            channel.enableVibration(true);

            channel.setLockscreenVisibility(
                    Notification.VISIBILITY_PUBLIC
            );

            NotificationManager manager =
                    getSystemService(
                            NotificationManager.class
                    );

            if (manager != null) {

                manager.createNotificationChannel(
                        channel
                );
            }
        }
    }

    // =========================================================
    // TRACKING NOTIFICATION
    // =========================================================

    private Notification createTrackingNotification(
            String message
    ) {

        Intent notificationIntent =
                new Intent(
                        this,
                        MainActivity.class
                );

        notificationIntent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        this,
                        100,
                        notificationIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        return new NotificationCompat.Builder(
                this,
                CHANNEL_ID
        )
                .setSmallIcon(
                        android.R.drawable.ic_dialog_map
                )
                .setContentTitle(
                        "WakeWay AI"
                )
                .setContentText(
                        message
                )
                .setContentIntent(
                        pendingIntent
                )
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(
                        NotificationCompat.PRIORITY_LOW
                )
                .setCategory(
                        NotificationCompat.CATEGORY_SERVICE
                )
                .build();
    }

    // =========================================================
    // UPDATE NOTIFICATION
    // =========================================================

    private void updateNotification(
            String message
    ) {

        NotificationManager manager =
                (NotificationManager)
                        getSystemService(
                                NOTIFICATION_SERVICE
                        );

        if (manager == null) {
            return;
        }

        manager.notify(
                NOTIFICATION_ID,
                createTrackingNotification(
                        message
                )
        );
    }

    // =========================================================
    // STOP JOURNEY
    // =========================================================

    private void stopJourneyTracking() {

        journeyActive = false;

        // -----------------------------------------------------
        // Remove location updates
        // -----------------------------------------------------

        if (fusedLocationClient != null
                && locationCallback != null) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
                    ||
                    ActivityCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED) {

                fusedLocationClient
                        .removeLocationUpdates(
                                locationCallback
                        );
            }
        }

        // -----------------------------------------------------
        // Remove foreground notification
        // -----------------------------------------------------

        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.N) {

            stopForeground(
                    STOP_FOREGROUND_REMOVE
            );

        } else {

            stopForeground(true);
        }

        stopSelf();
    }

    // =========================================================
    // ON DESTROY
    // =========================================================

    @Override
    public void onDestroy() {

        if (fusedLocationClient != null
                && locationCallback != null) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
                    ||
                    ActivityCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED) {

                fusedLocationClient
                        .removeLocationUpdates(
                                locationCallback
                        );
            }
        }

        journeyActive = false;

        super.onDestroy();
    }

    // =========================================================
    // BIND
    // =========================================================

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {

        return null;
    }
}