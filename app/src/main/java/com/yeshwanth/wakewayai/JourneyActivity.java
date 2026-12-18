package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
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

import java.util.Locale;

public class JourneyActivity extends AppCompatActivity {

    // =========================================================
    // REQUEST CODE
    // =========================================================

    private static final int LOCATION_PERMISSION_REQUEST = 2001;

    // =========================================================
    // UI
    // =========================================================

    private ImageView btnBack;

    private TextView tvDestination;
    private TextView tvTransport;
    private TextView tvCurrentLocation;
    private TextView tvGpsStatus;
    private TextView tvDistance;
    private TextView tvAlertDistance;
    private TextView tvJourneyStatus;

    private Button btnStartJourney;
    private Button btnStopJourney;

    // =========================================================
    // LOCATION
    // =========================================================

    private FusedLocationProviderClient fusedLocationClient;

    private LocationCallback locationCallback;

    private boolean journeyRunning = false;

    private Location currentLocation;

    // =========================================================
    // DATA RECEIVED FROM TRANSPORT
    // =========================================================

    private String destination = "";
    private String selectedTransport = "Bus";

    private double destinationLatitude = 0.0;
    private double destinationLongitude = 0.0;

    // Default alert distance = 500 meters
    private float alertDistanceMeters = 500f;

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_journey);

        initViews();

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        receiveJourneyData();

        setupLocationCallback();

        setupClickListeners();

        updateUI();

        checkLocationPermission();
    }

    // =========================================================
    // INITIALIZE VIEWS
    // =========================================================

    private void initViews() {

        btnBack = findViewById(R.id.btn_back);

        tvDestination = findViewById(R.id.tv_destination);
        tvTransport = findViewById(R.id.tv_transport);
        tvCurrentLocation = findViewById(R.id.tv_current_location);
        tvGpsStatus = findViewById(R.id.tv_gps_status);
        tvDistance = findViewById(R.id.tv_distance);
        tvAlertDistance = findViewById(R.id.tv_alert_distance);
        tvJourneyStatus = findViewById(R.id.tv_journey_status);

        btnStartJourney = findViewById(R.id.btn_start_journey);
        btnStopJourney = findViewById(R.id.btn_stop_journey);
    }

    // =========================================================
    // RECEIVE DATA
    // =========================================================

    private void receiveJourneyData() {

        Intent intent = getIntent();

        if (intent != null) {

            String receivedDestination =
                    intent.getStringExtra("destination");

            String receivedTransport =
                    intent.getStringExtra("transport");

            if (receivedDestination != null) {
                destination = receivedDestination;
            }

            if (receivedTransport != null) {
                selectedTransport = receivedTransport;
            }

            destinationLatitude =
                    intent.getDoubleExtra(
                            "destination_latitude",
                            0.0
                    );

            destinationLongitude =
                    intent.getDoubleExtra(
                            "destination_longitude",
                            0.0
                    );

            alertDistanceMeters =
                    intent.getFloatExtra(
                            "alert_distance",
                            500f
                    );
        }

        if (destination.isEmpty()) {
            destination = "Destination not selected";
        }

        if (selectedTransport.isEmpty()) {
            selectedTransport = "Bus";
        }
    }

    // =========================================================
    // CLICK LISTENERS
    // =========================================================

    private void setupClickListeners() {

        // BACK

        btnBack.setOnClickListener(v -> {

            stopJourney();

            finish();
        });


        // START JOURNEY

        btnStartJourney.setOnClickListener(v -> {

            if (!hasLocationPermission()) {

                requestLocationPermission();

                return;
            }

            startJourney();
        });


        // STOP JOURNEY

        btnStopJourney.setOnClickListener(v -> {

            stopJourney();

            Toast.makeText(
                    this,
                    "Journey stopped",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    // =========================================================
    // LOCATION PERMISSION
    // =========================================================

    private boolean hasLocationPermission() {

        return ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
                ||
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;
    }

    // =========================================================
    // CHECK PERMISSION
    // =========================================================

    private void checkLocationPermission() {

        if (!hasLocationPermission()) {

            requestLocationPermission();

        } else {

            getCurrentLocation();
        }
    }

    // =========================================================
    // REQUEST PERMISSION
    // =========================================================

    private void requestLocationPermission() {

        ActivityCompat.requestPermissions(
                this,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                LOCATION_PERMISSION_REQUEST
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
                LOCATION_PERMISSION_REQUEST) {

            if (hasLocationPermission()) {

                getCurrentLocation();

            } else {

                tvGpsStatus.setText(
                        "Location permission required"
                );

                Toast.makeText(
                        this,
                        "Please allow location permission",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // =========================================================
    // GET CURRENT LOCATION
    // =========================================================

    @SuppressWarnings("MissingPermission")
    private void getCurrentLocation() {

        if (!hasLocationPermission()) {
            return;
        }

        tvGpsStatus.setText(
                "Getting GPS location..."
        );

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        currentLocation = location;

                        updateCurrentLocationUI(
                                location
                        );

                        calculateDistanceToDestination(
                                location
                        );

                    } else {

                        tvGpsStatus.setText(
                                "Waiting for GPS..."
                        );

                        requestSingleLocation();
                    }
                });
    }

    // =========================================================
    // SINGLE LOCATION REQUEST
    // =========================================================

    @SuppressWarnings("MissingPermission")
    private void requestSingleLocation() {

        if (!hasLocationPermission()) {
            return;
        }

        LocationRequest request =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        2000
                )
                        .setMaxUpdates(1)
                        .build();

        fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
        );
    }

    // =========================================================
    // LOCATION CALLBACK
    // =========================================================

    private void setupLocationCallback() {

        locationCallback =
                new LocationCallback() {

                    @Override
                    public void onLocationResult(
                            @NonNull LocationResult locationResult) {

                        for (Location location :
                                locationResult.getLocations()) {

                            currentLocation = location;

                            updateCurrentLocationUI(
                                    location
                            );

                            calculateDistanceToDestination(
                                    location
                            );
                        }
                    }
                };
    }

    // =========================================================
    // START JOURNEY
    // =========================================================

    private void startJourney() {

        if (journeyRunning) {
            return;
        }

        if (!hasLocationPermission()) {

            requestLocationPermission();

            return;
        }

        journeyRunning = true;

        tvJourneyStatus.setText(
                "Journey is active"
        );

        tvGpsStatus.setText(
                "GPS tracking active"
        );

        btnStartJourney.setEnabled(false);
        btnStopJourney.setEnabled(true);

        startLocationUpdates();

        Toast.makeText(
                this,
                "Journey started",
                Toast.LENGTH_SHORT
        ).show();
    }

    // =========================================================
    // LOCATION UPDATES
    // =========================================================

    @SuppressWarnings("MissingPermission")
    private void startLocationUpdates() {

        if (!hasLocationPermission()) {
            return;
        }

        LocationRequest locationRequest =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        3000
                )
                        .setMinUpdateIntervalMillis(2000)
                        .setMaxUpdateDelayMillis(5000)
                        .build();

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
        );
    }

    // =========================================================
    // STOP JOURNEY
    // =========================================================

    private void stopJourney() {

        journeyRunning = false;

        if (fusedLocationClient != null
                && locationCallback != null) {

            fusedLocationClient.removeLocationUpdates(
                    locationCallback
            );
        }

        if (tvJourneyStatus != null) {

            tvJourneyStatus.setText(
                    "Journey stopped"
            );
        }

        if (tvGpsStatus != null) {

            tvGpsStatus.setText(
                    "GPS tracking stopped"
            );
        }

        if (btnStartJourney != null) {
            btnStartJourney.setEnabled(true);
        }

        if (btnStopJourney != null) {
            btnStopJourney.setEnabled(false);
        }
    }

    // =========================================================
    // UPDATE CURRENT LOCATION UI
    // =========================================================

    private void updateCurrentLocationUI(
            Location location) {

        if (tvCurrentLocation == null) {
            return;
        }

        double latitude =
                location.getLatitude();

        double longitude =
                location.getLongitude();

        String text =
                String.format(
                        Locale.getDefault(),
                        "%.6f, %.6f",
                        latitude,
                        longitude
                );

        tvCurrentLocation.setText(text);

        tvGpsStatus.setText(
                "GPS location available"
        );
    }

    // =========================================================
    // CALCULATE DISTANCE
    // =========================================================

    private void calculateDistanceToDestination(
            Location location) {

        /*
         * If destination coordinates are available,
         * calculate real GPS distance.
         */

        if (destinationLatitude == 0.0
                && destinationLongitude == 0.0) {

            tvDistance.setText(
                    "Distance: Destination location unavailable"
            );

            return;
        }

        Location destinationLocation =
                new Location("destination");

        destinationLocation.setLatitude(
                destinationLatitude
        );

        destinationLocation.setLongitude(
                destinationLongitude
        );

        float distance =
                location.distanceTo(
                        destinationLocation
                );

        updateDistanceUI(distance);

        if (journeyRunning) {

            checkArrival(distance);
        }
    }

    // =========================================================
    // UPDATE DISTANCE UI
    // =========================================================

    private void updateDistanceUI(
            float distanceMeters) {

        String distanceText;

        if (distanceMeters >= 1000) {

            distanceText =
                    String.format(
                            Locale.getDefault(),
                            "Distance: %.2f km",
                            distanceMeters / 1000f
                    );

        } else {

            distanceText =
                    String.format(
                            Locale.getDefault(),
                            "Distance: %.0f m",
                            distanceMeters
                    );
        }

        tvDistance.setText(distanceText);
    }

    // =========================================================
    // ARRIVAL CHECK
    // =========================================================

    private void checkArrival(
            float distanceMeters) {

        /*
         * Destination reached
         */

        if (distanceMeters <= 50) {

            tvJourneyStatus.setText(
                    "🎉 You have reached your destination!"
            );

            Toast.makeText(
                    this,
                    "Destination reached!",
                    Toast.LENGTH_LONG
            ).show();

            stopJourney();

            return;
        }


        /*
         * Alert distance
         */

        if (distanceMeters <= alertDistanceMeters) {

            tvJourneyStatus.setText(
                    "⚠️ You are near your destination"
            );

        } else {

            tvJourneyStatus.setText(
                    "Journey is active"
            );
        }
    }

    // =========================================================
    // UPDATE UI
    // =========================================================

    private void updateUI() {

        tvDestination.setText(
                destination
        );

        tvTransport.setText(
                selectedTransport
        );

        tvAlertDistance.setText(
                String.format(
                        Locale.getDefault(),
                        "Alert distance: %.0f m",
                        alertDistanceMeters
                )
        );

        tvJourneyStatus.setText(
                "Ready to start journey"
        );

        tvGpsStatus.setText(
                "Checking GPS..."
        );

        tvDistance.setText(
                "Distance: calculating..."
        );

        btnStopJourney.setEnabled(false);
    }

    // =========================================================
    // ON DESTROY
    // =========================================================

    @Override
    protected void onDestroy() {

        if (journeyRunning) {
            stopJourney();
        }

        super.onDestroy();
    }
}