package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.Marker;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.OnMapReadyCallback;
import org.maplibre.android.maps.Style;

import java.util.Locale;


/**
 * ============================================================
 * WakeWay AI
 * Journey Tracking Activity
 * ============================================================
 *
 * This Activity:
 *
 * 1. Displays the journey map.
 * 2. Displays current GPS location.
 * 3. Displays destination.
 * 4. Calculates remaining distance.
 * 5. Shows proximity alert.
 * 6. Detects destination reached.
 * 7. Starts JourneyTrackingService for background tracking.
 * 8. The Service handles missed-destination monitoring.
 *
 */
public class JourneyTrackingActivity extends AppCompatActivity
        implements OnMapReadyCallback {


    // ============================================================
    // CONSTANTS
    // ============================================================

    private static final int LOCATION_PERMISSION_REQUEST = 2001;

    private static final String MAP_STYLE =
            "https://tiles.openfreemap.org/styles/liberty";


    /*
     * Destination reached radius.
     *
     * If user is within 50 meters,
     * destination is considered reached.
     */
    private static final float DESTINATION_REACHED_RADIUS = 50f;


    /*
     * Destination near radius.
     *
     * Used for UI state.
     */
    private static final float DESTINATION_NEAR_RADIUS = 100f;


    /*
     * Destination passed radius.
     *
     * If user moves beyond this after
     * being near destination, we show
     * a possible missed-destination state.
     */
    private static final float DESTINATION_PASSED_RADIUS = 150f;


    // ============================================================
    // UI
    // ============================================================

    private MapView mapView;

    private MapLibreMap mapLibreMap;

    private TextView tvJourneyStatus;

    private TextView tvCurrentLocation;

    private TextView tvDestination;

    private TextView tvDistance;

    private TextView tvAlertDistance;

    private Button btnStopJourney;


    // ============================================================
    // LOCATION
    // ============================================================

    private FusedLocationProviderClient fusedLocationClient;

    private LocationCallback locationCallback;

    private Location currentLocation;


    // ============================================================
    // DESTINATION
    // ============================================================

    private double destinationLatitude = 0.0;

    private double destinationLongitude = 0.0;

    private String destinationName = "Destination";


    // ============================================================
    // ALERT
    // ============================================================

    private int alertDistanceMeters = 500;

    private boolean alertShown = false;


    // ============================================================
    // DESTINATION STATE
    // ============================================================

    private boolean destinationWasNear = false;

    private boolean destinationReached = false;

    private boolean destinationPassed = false;


    // ============================================================
    // MARKERS
    // ============================================================

    private Marker currentMarker;

    private Marker destinationMarker;


    // ============================================================
    // ON CREATE
    // ============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);


        // --------------------------------------------------------
        // Initialize MapLibre
        // --------------------------------------------------------

        MapLibre.getInstance(this);


        // --------------------------------------------------------
        // Layout
        // --------------------------------------------------------

        setContentView(
                R.layout.activity_journey_tracking
        );


        // --------------------------------------------------------
        // Initialize UI
        // --------------------------------------------------------

        initializeViews();


        // --------------------------------------------------------
        // Read destination information
        // --------------------------------------------------------

        readJourneyData();


        // --------------------------------------------------------
        // Display journey information
        // --------------------------------------------------------

        displayJourneyInformation();


        // --------------------------------------------------------
        // Location client
        // --------------------------------------------------------

        fusedLocationClient =
                LocationServices
                        .getFusedLocationProviderClient(
                                this
                        );


        // --------------------------------------------------------
        // Map
        // --------------------------------------------------------

        mapView =
                findViewById(
                        R.id.journey_map_view
                );

        mapView.onCreate(
                savedInstanceState
        );

        mapView.getMapAsync(this);


        // --------------------------------------------------------
        // Stop button
        // --------------------------------------------------------

        btnStopJourney.setOnClickListener(
                v -> stopJourney()
        );


        // --------------------------------------------------------
        // Location callback
        // --------------------------------------------------------

        createLocationCallback();


        // --------------------------------------------------------
        // Start tracking
        // --------------------------------------------------------

        checkLocationPermission();
    }


    // ============================================================
    // INITIALIZE VIEWS
    // ============================================================

    private void initializeViews() {

        mapView =
                findViewById(
                        R.id.journey_map_view
                );


        tvJourneyStatus =
                findViewById(
                        R.id.tv_journey_status
                );


        tvCurrentLocation =
                findViewById(
                        R.id.tv_journey_current
                );


        tvDestination =
                findViewById(
                        R.id.tv_journey_destination
                );


        tvDistance =
                findViewById(
                        R.id.tv_journey_distance
                );


        tvAlertDistance =
                findViewById(
                        R.id.tv_journey_alert
                );


        btnStopJourney =
                findViewById(
                        R.id.btn_stop_journey
                );
    }


    // ============================================================
    // READ JOURNEY DATA
    // ============================================================

    private void readJourneyData() {

        Intent intent =
                getIntent();


        destinationLatitude =
                intent.getDoubleExtra(
                        "destination_lat",
                        0.0
                );


        destinationLongitude =
                intent.getDoubleExtra(
                        "destination_lng",
                        0.0
                );


        String name =
                intent.getStringExtra(
                        "destination_name"
                );


        if (name != null
                && !name.trim().isEmpty()) {

            destinationName =
                    name.trim();
        }


        alertDistanceMeters =
                intent.getIntExtra(
                        "alert_distance",
                        500
                );


        /*
         * Safety check.
         */

        if (alertDistanceMeters <= 0) {

            alertDistanceMeters = 500;
        }
    }


    // ============================================================
    // DISPLAY JOURNEY INFORMATION
    // ============================================================

    private void displayJourneyInformation() {

        tvJourneyStatus.setText(
                "● Starting Journey..."
        );


        tvCurrentLocation.setText(
                "📍 Current Location\nGetting GPS location..."
        );


        tvDestination.setText(
                "🎯 " + destinationName
        );


        tvDistance.setText(
                "📏 Distance remaining: Calculating..."
        );


        tvAlertDistance.setText(
                "Wake-up alert: "
                        + formatDistance(
                        alertDistanceMeters
                )
        );
    }


    // ============================================================
    // MAP READY
    // ============================================================

    @Override
    public void onMapReady(
            @NonNull MapLibreMap map
    ) {

        mapLibreMap =
                map;


        mapLibreMap.setStyle(

                new Style.Builder()
                        .fromUri(
                                MAP_STYLE
                        ),

                style -> {

                    /*
                     * Add destination marker.
                     */

                    addDestinationMarker();


                    /*
                     * Move camera to destination.
                     */

                    LatLng destination =
                            new LatLng(
                                    destinationLatitude,
                                    destinationLongitude
                            );


                    mapLibreMap.animateCamera(

                            CameraUpdateFactory
                                    .newLatLngZoom(
                                            destination,
                                            13.0
                                    )
                    );


                    /*
                     * If GPS was already received,
                     * show current location.
                     */

                    if (currentLocation != null) {

                        updateCurrentMarker(
                                currentLocation
                        );
                    }
                }
        );
    }


    // ============================================================
    // ADD DESTINATION MARKER
    // ============================================================

    private void addDestinationMarker() {

        if (mapLibreMap == null) {

            return;
        }


        LatLng destination =
                new LatLng(
                        destinationLatitude,
                        destinationLongitude
                );


        /*
         * Remove old marker if necessary.
         */

        if (destinationMarker != null) {

            destinationMarker.remove();

            destinationMarker = null;
        }


        destinationMarker =
                mapLibreMap.addMarker(

                        new MarkerOptions()
                                .position(
                                        destination
                                )
                                .title(
                                        "Destination"
                                )
                                .snippet(
                                        destinationName
                                )
                );
    }


    // ============================================================
    // CREATE LOCATION CALLBACK
    // ============================================================

    private void createLocationCallback() {

        locationCallback =
                new LocationCallback() {

                    @Override
                    public void onLocationResult(
                            @NonNull LocationResult result
                    ) {

                        for (
                                Location location
                                : result.getLocations()
                        ) {

                            updateJourneyLocation(
                                    location
                            );
                        }
                    }
                };
    }


    // ============================================================
    // CHECK LOCATION PERMISSION
    // ============================================================

    private void checkLocationPermission() {

        boolean fineGranted =
                ContextCompat.checkSelfPermission(

                        this,

                        Manifest.permission
                                .ACCESS_FINE_LOCATION

                ) == PackageManager
                        .PERMISSION_GRANTED;


        boolean coarseGranted =
                ContextCompat.checkSelfPermission(

                        this,

                        Manifest.permission
                                .ACCESS_COARSE_LOCATION

                ) == PackageManager
                        .PERMISSION_GRANTED;


        if (fineGranted || coarseGranted) {

            startTracking();

        } else {

            ActivityCompat.requestPermissions(

                    this,

                    new String[]{

                            Manifest.permission
                                    .ACCESS_FINE_LOCATION,

                            Manifest.permission
                                    .ACCESS_COARSE_LOCATION

                    },

                    LOCATION_PERMISSION_REQUEST
            );
        }
    }


    // ============================================================
    // START TRACKING
    // ============================================================

    private void startTracking() {

        if (
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission
                                .ACCESS_FINE_LOCATION
                ) != PackageManager
                        .PERMISSION_GRANTED

                        &&

                        ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission
                                        .ACCESS_COARSE_LOCATION
                        ) != PackageManager
                                .PERMISSION_GRANTED
        ) {

            return;
        }


        /*
         * Start the foreground service.
         *
         * This is important because the Service
         * continues monitoring the journey when
         * this Activity is not visible.
         */

        startJourneyTrackingService();


        /*
         * Activity-level GPS updates.
         *
         * These update the visible map and UI.
         */

        LocationRequest locationRequest =

                new LocationRequest.Builder(

                        Priority.PRIORITY_HIGH_ACCURACY,

                        5000
                )

                        .setMinUpdateIntervalMillis(
                                3000
                        )

                        .setMinUpdateDistanceMeters(
                                5
                        )

                        .build();


        fusedLocationClient
                .requestLocationUpdates(

                        locationRequest,

                        locationCallback,

                        Looper.getMainLooper()
                );


        tvJourneyStatus.setText(
                "● Journey Active"
        );
    }


    // ============================================================
    // START FOREGROUND SERVICE
    // ============================================================

    private void startJourneyTrackingService() {

        Intent serviceIntent =
                new Intent(
                        this,
                        JourneyTrackingService.class
                );


        serviceIntent.setAction(
                JourneyTrackingService
                        .ACTION_START_JOURNEY
        );


        serviceIntent.putExtra(

                JourneyTrackingService
                        .EXTRA_DESTINATION_LAT,

                destinationLatitude
        );


        serviceIntent.putExtra(

                JourneyTrackingService
                        .EXTRA_DESTINATION_LNG,

                destinationLongitude
        );


        serviceIntent.putExtra(

                JourneyTrackingService
                        .EXTRA_ALERT_DISTANCE,

                alertDistanceMeters
        );


        /*
         * Android 8+ requires a foreground service
         * to be started correctly.
         */

        if (Build.VERSION.SDK_INT
                >= Build.VERSION_CODES.O) {

            ContextCompat.startForegroundService(

                    this,

                    serviceIntent
            );

        } else {

            startService(
                    serviceIntent
            );
        }
    }


    // ============================================================
    // LOCATION UPDATE
    // ============================================================

    private void updateJourneyLocation(
            Location location
    ) {

        if (location == null) {

            return;
        }


        currentLocation =
                location;


        // --------------------------------------------------------
        // CURRENT LOCATION TEXT
        // --------------------------------------------------------

        tvCurrentLocation.setText(

                String.format(

                        Locale.getDefault(),

                        "📍 Current Location\n"
                                + "%.6f, %.6f",

                        location.getLatitude(),

                        location.getLongitude()
                )
        );


        // --------------------------------------------------------
        // CALCULATE DISTANCE
        // --------------------------------------------------------

        float[] distanceResult =
                new float[1];


        Location.distanceBetween(

                location.getLatitude(),

                location.getLongitude(),

                destinationLatitude,

                destinationLongitude,

                distanceResult
        );


        float distanceMeters =
                distanceResult[0];


        // --------------------------------------------------------
        // DISTANCE DISPLAY
        // --------------------------------------------------------

        tvDistance.setText(

                "📏 Distance remaining: "
                        + formatDistance(
                        distanceMeters
                )
        );


        // --------------------------------------------------------
        // MAP MARKER
        // --------------------------------------------------------

        updateCurrentMarker(
                location
        );


        // --------------------------------------------------------
        // DESTINATION STATE
        // --------------------------------------------------------

        updateDestinationState(
                distanceMeters
        );


        // --------------------------------------------------------
        // APPROACHING ALERT
        // --------------------------------------------------------

        if (
                !alertShown
                        &&
                        distanceMeters
                                <= alertDistanceMeters
        ) {

            alertShown = true;

            showWakeUpAlert();
        }
    }


    // ============================================================
    // DESTINATION STATE
    // ============================================================

    private void updateDestinationState(
            float distanceMeters
    ) {

        // --------------------------------------------------------
        // DESTINATION REACHED
        // --------------------------------------------------------

        if (
                distanceMeters
                        <= DESTINATION_REACHED_RADIUS
        ) {

            if (!destinationReached) {

                destinationReached =
                        true;

                destinationPassed =
                        false;

                tvJourneyStatus.setText(
                        "✓ Destination Reached"
                );

                showDestinationReachedMessage();
            }


            return;
        }


        // --------------------------------------------------------
        // USER IS NEAR DESTINATION
        // --------------------------------------------------------

        if (
                distanceMeters
                        <= DESTINATION_NEAR_RADIUS
        ) {

            destinationWasNear =
                    true;


            if (!destinationPassed) {

                tvJourneyStatus.setText(
                        "📍 You are near your destination"
                );
            }


            return;
        }


        // --------------------------------------------------------
        // USER MOVED AWAY
        // --------------------------------------------------------

        if (
                destinationWasNear
                        &&
                        !destinationPassed
                        &&
                        distanceMeters
                                >= DESTINATION_PASSED_RADIUS
        ) {

            destinationPassed =
                    true;

            destinationReached =
                    false;


            tvJourneyStatus.setText(
                    "⚠️ You may have passed your destination"
            );


            showPossibleMissedDestinationMessage();
        }
    }


    // ============================================================
    // UPDATE CURRENT MARKER
    // ============================================================

    private void updateCurrentMarker(
            Location location
    ) {

        if (mapLibreMap == null) {

            return;
        }


        LatLng current =
                new LatLng(

                        location.getLatitude(),

                        location.getLongitude()
                );


        /*
         * Remove old current marker.
         */

        if (currentMarker != null) {

            currentMarker.remove();

            currentMarker = null;
        }


        /*
         * Add new current marker.
         */

        currentMarker =
                mapLibreMap.addMarker(

                        new MarkerOptions()
                                .position(
                                        current
                                )
                                .title(
                                        "You are here"
                                )
                );


        /*
         * Keep camera focused on user.
         */

        mapLibreMap.animateCamera(

                CameraUpdateFactory
                        .newLatLngZoom(
                                current,
                                15.0
                        )
        );
    }


    // ============================================================
    // WAKE-UP ALERT
    // ============================================================

    private void showWakeUpAlert() {

        Toast.makeText(

                this,

                "🔔 Wake-up Alert!\n"
                        + "You are "
                        + formatDistance(
                        alertDistanceMeters
                )
                        + " from your destination.",

                Toast.LENGTH_LONG

        ).show();


        tvJourneyStatus.setText(
                "🔔 Wake-up Alert • Destination nearby"
        );
    }


    // ============================================================
    // DESTINATION REACHED MESSAGE
    // ============================================================

    private void showDestinationReachedMessage() {

        Toast.makeText(

                this,

                "🎯 You have reached your destination!",

                Toast.LENGTH_LONG

        ).show();


        tvJourneyStatus.setText(
                "✓ Destination Reached"
        );
    }


    // ============================================================
    // POSSIBLE MISSED DESTINATION
    // ============================================================

    private void showPossibleMissedDestinationMessage() {

        Toast.makeText(

                this,

                "⚠️ You may have passed your destination.\n"
                        + "WakeWay AI is monitoring your journey.",

                Toast.LENGTH_LONG

        ).show();
    }


    // ============================================================
    // FORMAT DISTANCE - FLOAT
    // ============================================================

    private String formatDistance(
            float meters
    ) {

        if (meters >= 1000) {

            return String.format(

                    Locale.getDefault(),

                    "%.2f km",

                    meters / 1000.0
            );
        }


        return String.format(

                Locale.getDefault(),

                "%.0f m",

                meters
        );
    }


    // ============================================================
    // FORMAT DISTANCE - INT
    // ============================================================

    private String formatDistance(
            int meters
    ) {

        if (meters >= 1000) {

            return String.format(

                    Locale.getDefault(),

                    "%.1f km",

                    meters / 1000.0
            );
        }


        return meters + " m";
    }


    // ============================================================
    // STOP JOURNEY
    // ============================================================

    private void stopJourney() {

        /*
         * Stop Activity location updates.
         */

        stopActivityLocationTracking();


        /*
         * Tell JourneyTrackingService to stop.
         */

        Intent serviceIntent =
                new Intent(

                        this,

                        JourneyTrackingService.class
                );


        serviceIntent.setAction(

                JourneyTrackingService
                        .ACTION_STOP_JOURNEY
        );


        try {

            startService(
                    serviceIntent
            );

        } catch (Exception ignored) {

        }


        /*
         * User message.
         */

        Toast.makeText(

                this,

                "Journey stopped",

                Toast.LENGTH_SHORT

        ).show();


        finish();
    }


    // ============================================================
    // STOP ACTIVITY LOCATION TRACKING
    // ============================================================

    private void stopActivityLocationTracking() {

        if (
                fusedLocationClient != null
                        &&
                        locationCallback != null
        ) {

            if (
                    ActivityCompat.checkSelfPermission(
                            this,
                            Manifest.permission
                                    .ACCESS_FINE_LOCATION
                    ) == PackageManager
                            .PERMISSION_GRANTED

                            ||

                            ActivityCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission
                                            .ACCESS_COARSE_LOCATION
                            ) == PackageManager
                                    .PERMISSION_GRANTED
            ) {

                fusedLocationClient
                        .removeLocationUpdates(
                                locationCallback
                        );
            }
        }
    }


    // ============================================================
    // PERMISSION RESULT
    // ============================================================

    @Override
    public void onRequestPermissionsResult(

            int requestCode,

            @NonNull String[] permissions,

            @NonNull int[] grantResults

    ) {

        super.onRequestPermissionsResult(

                requestCode,

                permissions,

                grantResults
        );


        if (
                requestCode
                        == LOCATION_PERMISSION_REQUEST
        ) {

            boolean granted =
                    false;


            /*
             * Check all returned permissions.
             */

            for (int result : grantResults) {

                if (
                        result
                                == PackageManager
                                .PERMISSION_GRANTED
                ) {

                    granted = true;

                    break;
                }
            }


            if (granted) {

                startTracking();

            } else {

                tvJourneyStatus.setText(
                        "⚠️ Location permission required"
                );


                Toast.makeText(

                        this,

                        "Location permission is required to track your journey.",

                        Toast.LENGTH_LONG

                ).show();
            }
        }
    }


    // ============================================================
    // ACTIVITY LIFECYCLE - START
    // ============================================================

    @Override
    protected void onStart() {

        super.onStart();


        if (mapView != null) {

            mapView.onStart();
        }
    }


    // ============================================================
    // ACTIVITY LIFECYCLE - RESUME
    // ============================================================

    @Override
    protected void onResume() {

        super.onResume();


        if (mapView != null) {

            mapView.onResume();
        }
    }


    // ============================================================
    // ACTIVITY LIFECYCLE - PAUSE
    // ============================================================

    @Override
    protected void onPause() {

        if (mapView != null) {

            mapView.onPause();
        }


        super.onPause();
    }


    // ============================================================
    // ACTIVITY LIFECYCLE - STOP
    // ============================================================

    @Override
    protected void onStop() {

        if (mapView != null) {

            mapView.onStop();
        }


        super.onStop();
    }


    // ============================================================
    // ACTIVITY LIFECYCLE - DESTROY
    // ============================================================

    @Override
    protected void onDestroy() {

        /*
         * Stop ONLY the Activity's location listener.
         *
         * Do NOT stop JourneyTrackingService here.
         *
         * This allows the foreground service to continue
         * monitoring the journey when the Activity is not visible.
         */

        stopActivityLocationTracking();


        if (mapView != null) {

            mapView.onDestroy();
        }


        super.onDestroy();
    }


    // ============================================================
    // LOW MEMORY
    // ============================================================

    @Override
    public void onLowMemory() {

        super.onLowMemory();


        if (mapView != null) {

            mapView.onLowMemory();
        }
    }


    // ============================================================
    // SAVE INSTANCE STATE
    // ============================================================

    @Override
    protected void onSaveInstanceState(

            @NonNull Bundle outState

    ) {

        super.onSaveInstanceState(
                outState
        );


        if (mapView != null) {

            mapView.onSaveInstanceState(
                    outState
            );
        }
    }
}