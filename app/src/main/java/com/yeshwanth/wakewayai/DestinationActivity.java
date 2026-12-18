package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;
import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.Marker;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.OnMapReadyCallback;
import org.maplibre.android.maps.Style;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class DestinationActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    // ============================================================
    // CONSTANTS
    // ============================================================

    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 1002;

    private static final String MAP_STYLE =
            "https://tiles.openfreemap.org/styles/liberty";


    // ============================================================
    // UI
    // ============================================================

    private EditText etDestination;

    private Button btnSearchDestination;
    private Button btnStartJourney;
    private Button btnBack;

    private TextView tvCurrentLocation;
    private TextView tvMapStatus;
    private TextView tvSelectedDistance;

    private RadioGroup rgAlertDistance;


    // ============================================================
    // MAP
    // ============================================================

    private MapView mapView;
    private MapLibreMap mapLibreMap;

    private Marker currentLocationMarker;
    private Marker destinationMarker;


    // ============================================================
    // LOCATION
    // ============================================================

    private FusedLocationProviderClient fusedLocationClient;

    private Location currentLocation;


    // ============================================================
    // DESTINATION
    // ============================================================

    private LatLng destinationLocation;

    private String destinationName = "";


    // ============================================================
    // ALERT DISTANCE
    // ============================================================

    private int alertDistanceMeters = 500;


    // ============================================================
    // ON CREATE
    // ============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // Initialize MapLibre before MapView
        MapLibre.getInstance(this);

        setContentView(R.layout.activity_destination);


        // --------------------------------------------------------
        // FIND UI
        // --------------------------------------------------------

        etDestination = findViewById(R.id.et_destination);

        btnSearchDestination =
                findViewById(R.id.btn_search_destination);

        btnStartJourney =
                findViewById(R.id.btn_start_journey);

        btnBack =
                findViewById(R.id.btn_back);

        tvCurrentLocation =
                findViewById(R.id.tv_current_location);

        tvMapStatus =
                findViewById(R.id.tv_map_status);

        tvSelectedDistance =
                findViewById(R.id.tv_selected_distance);

        rgAlertDistance =
                findViewById(R.id.rg_alert_distance);


        // --------------------------------------------------------
        // LOCATION CLIENT
        // --------------------------------------------------------

        fusedLocationClient =
                LocationServices
                        .getFusedLocationProviderClient(this);


        // --------------------------------------------------------
        // MAP
        // --------------------------------------------------------

        mapView =
                findViewById(R.id.map_view);

        mapView.onCreate(savedInstanceState);

        mapView.getMapAsync(this);


        // --------------------------------------------------------
        // BACK BUTTON
        // --------------------------------------------------------

        btnBack.setOnClickListener(v -> finish());


        // --------------------------------------------------------
        // SEARCH DESTINATION
        // --------------------------------------------------------

        btnSearchDestination.setOnClickListener(
                v -> searchDestination()
        );


        // --------------------------------------------------------
        // ALERT DISTANCE
        // --------------------------------------------------------

        rgAlertDistance.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    if (checkedId == R.id.rb_500m) {

                        alertDistanceMeters = 500;

                        tvSelectedDistance.setText(
                                "Alert distance: 500 meters"
                        );

                    } else if (checkedId == R.id.rb_1km) {

                        alertDistanceMeters = 1000;

                        tvSelectedDistance.setText(
                                "Alert distance: 1 kilometer"
                        );

                    } else if (checkedId == R.id.rb_2km) {

                        alertDistanceMeters = 2000;

                        tvSelectedDistance.setText(
                                "Alert distance: 2 kilometers"
                        );
                    }
                }
        );


        // Default = 500 meters

        rgAlertDistance.check(R.id.rb_500m);


        // --------------------------------------------------------
        // START JOURNEY
        // --------------------------------------------------------

        btnStartJourney.setOnClickListener(
                v -> startJourney()
        );


        // --------------------------------------------------------
        // REQUEST NOTIFICATION PERMISSION
        // --------------------------------------------------------

        requestNotificationPermission();


        // --------------------------------------------------------
        // GET LOCATION
        // --------------------------------------------------------

        getCurrentLocation();


        // --------------------------------------------------------
        // MAP TAP
        // --------------------------------------------------------

        setupMapTap();
    }


    // ============================================================
    // MAP TAP
    // ============================================================

    private void setupMapTap() {

        mapView.setOnTouchListener(
                new View.OnTouchListener() {

                    private long downTime;

                    @Override
                    public boolean onTouch(
                            View v,
                            MotionEvent event
                    ) {

                        if (event.getAction()
                                == MotionEvent.ACTION_DOWN) {

                            downTime =
                                    System.currentTimeMillis();

                            return false;
                        }

                        if (event.getAction()
                                == MotionEvent.ACTION_UP) {

                            long duration =
                                    System.currentTimeMillis()
                                            - downTime;

                            if (duration < 300) {

                                openFullScreenMap();
                            }

                            return false;
                        }

                        return false;
                    }
                }
        );
    }


    // ============================================================
    // NOTIFICATION PERMISSION
    // ============================================================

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


    // ============================================================
    // MAP READY
    // ============================================================

    @Override
    public void onMapReady(
            @NonNull MapLibreMap map
    ) {

        mapLibreMap = map;

        mapLibreMap.setStyle(
                new Style.Builder()
                        .fromUri(MAP_STYLE),

                style -> {

                    if (tvMapStatus != null) {

                        tvMapStatus.setText(
                                "Map ready • Getting your location..."
                        );
                    }

                    if (currentLocation != null) {

                        showCurrentLocation(
                                currentLocation
                        );
                    }

                    if (destinationLocation != null) {

                        showDestinationOnMap(
                                destinationLocation,
                                destinationName
                        );
                    }
                }
        );
    }


    // ============================================================
    // GET CURRENT LOCATION
    // ============================================================

    @SuppressWarnings("MissingPermission")
    private void getCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
                &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST
            );

            return;
        }


        tvCurrentLocation.setText(
                "Getting current location..."
        );


        fusedLocationClient
                .getLastLocation()
                .addOnSuccessListener(
                        this,
                        location -> {

                            if (location != null) {

                                currentLocation =
                                        location;

                                showCurrentLocation(
                                        location
                                );

                            } else {

                                tvCurrentLocation.setText(
                                        "Location unavailable"
                                );

                                tvMapStatus.setText(
                                        "Waiting for GPS location..."
                                );
                            }
                        }
                )
                .addOnFailureListener(
                        this,
                        e -> {

                            tvCurrentLocation.setText(
                                    "Unable to get location"
                            );

                            tvMapStatus.setText(
                                    "Location error"
                            );
                        }
                );
    }


    // ============================================================
    // SHOW CURRENT LOCATION
    // ============================================================

    private void showCurrentLocation(
            Location location
    ) {

        if (location == null) {
            return;
        }


        double latitude =
                location.getLatitude();

        double longitude =
                location.getLongitude();


        tvCurrentLocation.setText(
                String.format(
                        "Current Location: %.6f, %.6f",
                        latitude,
                        longitude
                )
        );


        if (mapLibreMap == null) {
            return;
        }


        LatLng currentLatLng =
                new LatLng(
                        latitude,
                        longitude
                );


        // Remove old marker

        if (currentLocationMarker != null) {

            currentLocationMarker.remove();
        }


        // Add new marker

        currentLocationMarker =
                mapLibreMap.addMarker(
                        new MarkerOptions()
                                .position(currentLatLng)
                                .title("Current Location")
                );


        // Move camera

        mapLibreMap.animateCamera(
                CameraUpdateFactory
                        .newLatLngZoom(
                                currentLatLng,
                                15.0
                        )
        );


        tvMapStatus.setText(
                "Current location found • Tap map to expand"
        );
    }


    // ============================================================
    // SEARCH DESTINATION
    // ============================================================

    private void searchDestination() {

        String destination =
                etDestination
                        .getText()
                        .toString()
                        .trim();


        // --------------------------------------------------------
        // VALIDATE
        // --------------------------------------------------------

        if (destination.isEmpty()) {

            etDestination.setError(
                    "Enter your destination"
            );

            etDestination.requestFocus();

            Toast.makeText(
                    this,
                    "Please enter a destination",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // --------------------------------------------------------
        // BUTTON LOADING
        // --------------------------------------------------------

        btnSearchDestination.setEnabled(false);

        btnSearchDestination.setText(
                "Searching..."
        );

        tvMapStatus.setText(
                "Searching for " + destination + "..."
        );


        // --------------------------------------------------------
        // NOMINATIM SEARCH
        // --------------------------------------------------------

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                String encodedDestination =
                        URLEncoder.encode(
                                destination,
                                "UTF-8"
                        );


                String urlString =
                        "https://nominatim.openstreetmap.org/search"
                                + "?q="
                                + encodedDestination
                                + "&format=json"
                                + "&limit=1";


                URL url =
                        new URL(urlString);


                connection =
                        (HttpURLConnection)
                                url.openConnection();


                connection.setRequestMethod(
                        "GET"
                );


                connection.setConnectTimeout(
                        10000
                );


                connection.setReadTimeout(
                        10000
                );


                connection.setRequestProperty(
                        "User-Agent",
                        "WakeWayAI/1.0"
                );


                InputStream inputStream =
                        connection.getInputStream();


                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        inputStream
                                )
                        );


                StringBuilder response =
                        new StringBuilder();


                String line;

                while (
                        (line = reader.readLine())
                                != null
                ) {

                    response.append(line);
                }


                reader.close();


                JSONArray results =
                        new JSONArray(
                                response.toString()
                        );


                // ------------------------------------------------
                // NO RESULT
                // ------------------------------------------------

                if (results.length() == 0) {

                    runOnUiThread(() -> {

                        btnSearchDestination
                                .setEnabled(true);

                        btnSearchDestination
                                .setText(
                                        "Search Destination"
                                );

                        tvMapStatus.setText(
                                "Destination not found"
                        );

                        Toast.makeText(
                                DestinationActivity.this,
                                "Destination not found. Try another name.",
                                Toast.LENGTH_LONG
                        ).show();
                    });

                    return;
                }


                // ------------------------------------------------
                // GET RESULT
                // ------------------------------------------------

                JSONObject result =
                        results.getJSONObject(0);


                double latitude =
                        Double.parseDouble(
                                result.getString("lat")
                        );


                double longitude =
                        Double.parseDouble(
                                result.getString("lon")
                        );


                String displayName =
                        result.optString(
                                "display_name",
                                destination
                        );


                LatLng location =
                        new LatLng(
                                latitude,
                                longitude
                        );


                // ------------------------------------------------
                // UPDATE UI
                // ------------------------------------------------

                runOnUiThread(() -> {

                    destinationLocation =
                            location;

                    destinationName =
                            displayName;


                    showDestinationOnMap(
                            location,
                            displayName
                    );


                    btnSearchDestination
                            .setEnabled(true);

                    btnSearchDestination
                            .setText(
                                    "Search Destination"
                            );


                    // Show the short name in the field

                    etDestination.setText(
                            destination
                    );

                });


            } catch (Exception e) {

                runOnUiThread(() -> {

                    btnSearchDestination
                            .setEnabled(true);

                    btnSearchDestination
                            .setText(
                                    "Search Destination"
                            );

                    tvMapStatus.setText(
                            "Destination search failed"
                    );

                    Toast.makeText(
                            DestinationActivity.this,
                            "Search failed. Check your internet connection.",
                            Toast.LENGTH_LONG
                    ).show();
                });


            } finally {

                if (connection != null) {

                    connection.disconnect();
                }
            }

        }).start();
    }


    // ============================================================
    // SHOW DESTINATION
    // ============================================================

    private void showDestinationOnMap(
            LatLng location,
            String name
    ) {

        if (mapLibreMap == null) {
            return;
        }


        // Remove previous destination marker

        if (destinationMarker != null) {

            destinationMarker.remove();
        }


        // Add destination marker

        destinationMarker =
                mapLibreMap.addMarker(
                        new MarkerOptions()
                                .position(location)
                                .title("Destination")
                                .snippet(name)
                );


        // Move camera

        mapLibreMap.animateCamera(
                CameraUpdateFactory
                        .newLatLngZoom(
                                location,
                                15.0
                        )
        );


        tvMapStatus.setText(
                "Destination found • Tap map to expand"
        );


        Toast.makeText(
                this,
                "Destination found",
                Toast.LENGTH_SHORT
        ).show();
    }


    // ============================================================
    // OPEN FULL SCREEN MAP
    // ============================================================

    private void openFullScreenMap() {

        if (currentLocation == null) {

            Toast.makeText(
                    this,
                    "Current location is not available yet",
                    Toast.LENGTH_SHORT
            ).show();

            getCurrentLocation();

            return;
        }


        if (destinationLocation == null) {

            Toast.makeText(
                    this,
                    "Search a destination first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        Intent intent =
                new Intent(
                        DestinationActivity.this,
                        MapFullScreenActivity.class
                );


        intent.putExtra(
                "current_lat",
                currentLocation.getLatitude()
        );


        intent.putExtra(
                "current_lng",
                currentLocation.getLongitude()
        );


        intent.putExtra(
                "destination_lat",
                destinationLocation.getLatitude()
        );


        intent.putExtra(
                "destination_lng",
                destinationLocation.getLongitude()
        );


        intent.putExtra(
                "destination_name",
                destinationName
        );


        intent.putExtra(
                "alert_distance",
                alertDistanceMeters
        );


        intent.putExtra(
                "journey_active",
                false
        );


        startActivity(intent);
    }


    // ============================================================
    // START JOURNEY
    // ============================================================

    private void startJourney() {

        // --------------------------------------------------------
        // CHECK DESTINATION
        // --------------------------------------------------------

        if (destinationLocation == null) {

            Toast.makeText(
                    this,
                    "Please search a destination first",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }


        // --------------------------------------------------------
        // CHECK CURRENT LOCATION
        // --------------------------------------------------------

        if (currentLocation == null) {

            Toast.makeText(
                    this,
                    "Current location is not available yet",
                    Toast.LENGTH_LONG
            ).show();

            getCurrentLocation();

            return;
        }


        // --------------------------------------------------------
        // CHECK NOTIFICATION PERMISSION
        // --------------------------------------------------------

        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(
                        this,
                        "Please allow notification permission for journey alerts",
                        Toast.LENGTH_LONG
                ).show();

                requestNotificationPermission();

                return;
            }
        }


        // --------------------------------------------------------
        // CREATE SERVICE INTENT
        // --------------------------------------------------------

        Intent serviceIntent =
                new Intent(
                        this,
                        JourneyTrackingService.class
                );


        serviceIntent.setAction(
                JourneyTrackingService.ACTION_START_JOURNEY
        );


        serviceIntent.putExtra(
                JourneyTrackingService.EXTRA_DESTINATION_LAT,
                destinationLocation.getLatitude()
        );


        serviceIntent.putExtra(
                JourneyTrackingService.EXTRA_DESTINATION_LNG,
                destinationLocation.getLongitude()
        );


        serviceIntent.putExtra(
                JourneyTrackingService.EXTRA_ALERT_DISTANCE,
                alertDistanceMeters
        );


        // --------------------------------------------------------
        // START TRACKING SERVICE
        // --------------------------------------------------------

        try {

            if (Build.VERSION.SDK_INT >=
                    Build.VERSION_CODES.O) {

                startForegroundService(
                        serviceIntent
                );

            } else {

                startService(
                        serviceIntent
                );
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to start journey tracking",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }


        // --------------------------------------------------------
        // OPEN JOURNEY MAP
        // --------------------------------------------------------

        Intent mapIntent =
                new Intent(
                        DestinationActivity.this,
                        MapFullScreenActivity.class
                );


        mapIntent.putExtra(
                "current_lat",
                currentLocation.getLatitude()
        );


        mapIntent.putExtra(
                "current_lng",
                currentLocation.getLongitude()
        );


        mapIntent.putExtra(
                "destination_lat",
                destinationLocation.getLatitude()
        );


        mapIntent.putExtra(
                "destination_lng",
                destinationLocation.getLongitude()
        );


        mapIntent.putExtra(
                "destination_name",
                destinationName
        );


        mapIntent.putExtra(
                "alert_distance",
                alertDistanceMeters
        );


        mapIntent.putExtra(
                "journey_active",
                true
        );


        startActivity(mapIntent);


        Toast.makeText(
                this,
                "Journey started. WakeWay AI is tracking your location.",
                Toast.LENGTH_LONG
        ).show();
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


        // --------------------------------------------------------
        // LOCATION
        // --------------------------------------------------------

        if (requestCode ==
                LOCATION_PERMISSION_REQUEST) {

            boolean locationGranted = false;


            for (int result : grantResults) {

                if (result ==
                        PackageManager.PERMISSION_GRANTED) {

                    locationGranted = true;

                    break;
                }
            }


            if (locationGranted) {

                getCurrentLocation();

            } else {

                tvCurrentLocation.setText(
                        "Location permission required"
                );

                tvMapStatus.setText(
                        "Please allow location permission"
                );

                Toast.makeText(
                        this,
                        "Location permission is required for journey tracking",
                        Toast.LENGTH_LONG
                ).show();
            }
        }


        // --------------------------------------------------------
        // NOTIFICATION
        // --------------------------------------------------------

        if (requestCode ==
                NOTIFICATION_PERMISSION_REQUEST) {

            if (grantResults.length > 0
                    &&
                    grantResults[0] ==
                            PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(
                        this,
                        "Journey notifications enabled",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }


    // ============================================================
    // MAPVIEW LIFECYCLE
    // ============================================================

    @Override
    protected void onStart() {

        super.onStart();

        if (mapView != null) {
            mapView.onStart();
        }
    }


    @Override
    protected void onResume() {

        super.onResume();

        if (mapView != null) {
            mapView.onResume();
        }
    }


    @Override
    protected void onPause() {

        if (mapView != null) {
            mapView.onPause();
        }

        super.onPause();
    }


    @Override
    protected void onStop() {

        if (mapView != null) {
            mapView.onStop();
        }

        super.onStop();
    }


    @Override
    protected void onDestroy() {

        if (mapView != null) {
            mapView.onDestroy();
        }

        super.onDestroy();
    }


    @Override
    public void onLowMemory() {

        super.onLowMemory();

        if (mapView != null) {
            mapView.onLowMemory();
        }
    }


    @Override
    protected void onSaveInstanceState(
            @NonNull Bundle outState
    ) {

        if (mapView != null) {

            mapView.onSaveInstanceState(
                    outState
            );
        }

        super.onSaveInstanceState(
                outState
        );
    }
}