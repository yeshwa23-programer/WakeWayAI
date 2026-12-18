package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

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
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.layers.Property;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.sources.GeoJsonSource;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

public class MapFullScreenActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    // ============================================================
    // CONSTANTS
    // ============================================================

    private static final int LOCATION_PERMISSION_REQUEST = 3001;

    private static final String MAP_STYLE =
            "https://tiles.openfreemap.org/styles/liberty";

    private static final String OSRM_URL =
            "https://router.project-osrm.org/route/v1/driving/";

    private static final String ROUTE_SOURCE_ID =
            "wakeway-route-source";

    private static final String ROUTE_LAYER_ID =
            "wakeway-route-layer";

    private static final float REROUTE_DISTANCE_METERS = 100;


    // ============================================================
    // MAP
    // ============================================================

    private MapView fullMapView;

    private MapLibreMap mapLibreMap;

    private Marker currentLocationMarker;

    private Marker destinationMarker;


    // ============================================================
    // LOCATION
    // ============================================================

    private FusedLocationProviderClient fusedLocationClient;

    private LocationCallback locationCallback;

    private Location currentLocation;


    // ============================================================
    // DESTINATION
    // ============================================================

    private double destinationLat = 0.0;

    private double destinationLng = 0.0;

    private String destinationName = "Destination";


    // ============================================================
    // UI
    // ============================================================

    private Button btnBack;

    private Button btnStopJourney;

    private TextView tvMapTitle;

    private TextView tvCurrentMap;

    private TextView tvDestinationMap;


    // ============================================================
    // JOURNEY
    // ============================================================

    private boolean journeyActive = false;

    private boolean firstLocationUpdate = true;


    // ============================================================
    // ROUTING
    // ============================================================

    private Location lastRoutedLocation;

    private boolean routeRequestRunning = false;


    // ============================================================
    // ON CREATE
    // ============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        MapLibre.getInstance(this);

        setContentView(
                R.layout.activity_map_full_screen
        );


        // --------------------------------------------------------
        // GET DESTINATION
        // --------------------------------------------------------

        destinationLat =
                getIntent().getDoubleExtra(
                        "destination_lat",
                        0.0
                );

        destinationLng =
                getIntent().getDoubleExtra(
                        "destination_lng",
                        0.0
                );

        String receivedName =
                getIntent().getStringExtra(
                        "destination_name"
                );

        if (receivedName != null
                && !receivedName.trim().isEmpty()) {

            destinationName = receivedName;
        }


        journeyActive =
                getIntent().getBooleanExtra(
                        "journey_active",
                        false
                );


        // --------------------------------------------------------
        // FIND VIEWS
        // --------------------------------------------------------

        fullMapView =
                findViewById(
                        R.id.full_map_view
                );

        btnBack =
                findViewById(
                        R.id.btn_full_map_back
                );

        btnStopJourney =
                findViewById(
                        R.id.btn_stop_journey
                );

        tvMapTitle =
                findViewById(
                        R.id.tv_map_title
                );

        tvCurrentMap =
                findViewById(
                        R.id.tv_current_map
                );

        tvDestinationMap =
                findViewById(
                        R.id.tv_destination_map
                );


        // --------------------------------------------------------
        // TITLE
        // --------------------------------------------------------

        if (tvMapTitle != null) {

            if (journeyActive) {

                tvMapTitle.setText(
                        "Journey Active"
                );

            } else {

                tvMapTitle.setText(
                        "Your Journey"
                );
            }
        }


        // --------------------------------------------------------
        // DESTINATION TEXT
        // --------------------------------------------------------

        if (tvDestinationMap != null) {

            tvDestinationMap.setText(
                    "Destination: "
                            + destinationName
            );
        }


        // --------------------------------------------------------
        // BACK BUTTON
        // --------------------------------------------------------

        if (btnBack != null) {

            btnBack.setOnClickListener(
                    v -> finish()
            );
        }


        // --------------------------------------------------------
        // STOP JOURNEY BUTTON
        // --------------------------------------------------------

        if (btnStopJourney != null) {

            btnStopJourney.setOnClickListener(
                    v -> stopJourney()
            );
        }


        // --------------------------------------------------------
        // LOCATION CLIENT
        // --------------------------------------------------------

        fusedLocationClient =
                LocationServices
                        .getFusedLocationProviderClient(
                                this
                        );


        // --------------------------------------------------------
        // MAP
        // --------------------------------------------------------

        fullMapView.onCreate(
                savedInstanceState
        );

        fullMapView.getMapAsync(
                this
        );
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

                    showDestination();

                    startLiveLocationTracking();
                }
        );
    }


    // ============================================================
    // SHOW DESTINATION
    // ============================================================

    private void showDestination() {

        if (mapLibreMap == null) {

            return;
        }

        if (destinationLat == 0.0
                && destinationLng == 0.0) {

            return;
        }


        LatLng destination =
                new LatLng(
                        destinationLat,
                        destinationLng
                );


        if (destinationMarker != null) {

            destinationMarker.remove();
        }


        destinationMarker =
                mapLibreMap.addMarker(

                        new MarkerOptions()
                                .position(destination)
                                .title("Destination")
                                .snippet(destinationName)
                );
    }


    // ============================================================
    // START GPS TRACKING
    // ============================================================

    private void startLiveLocationTracking() {

        if (
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
                        &&
                        ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        ) != PackageManager.PERMISSION_GRANTED
        ) {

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


        LocationRequest locationRequest =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        3000
                )
                        .setMinUpdateIntervalMillis(2000)
                        .setMinUpdateDistanceMeters(3)
                        .build();


        locationCallback =
                new LocationCallback() {

                    @Override
                    public void onLocationResult(
                            @NonNull LocationResult result
                    ) {

                        Location location =
                                result.getLastLocation();

                        if (location != null) {

                            updateCurrentLocation(
                                    location
                            );
                        }
                    }
                };


        fusedLocationClient
                .requestLocationUpdates(
                        locationRequest,
                        locationCallback,
                        Looper.getMainLooper()
                );
    }


    // ============================================================
    // UPDATE CURRENT LOCATION
    // ============================================================

    private void updateCurrentLocation(
            Location location
    ) {

        if (location == null) {

            return;
        }


        currentLocation =
                location;


        double latitude =
                location.getLatitude();

        double longitude =
                location.getLongitude();


        LatLng currentLatLng =
                new LatLng(
                        latitude,
                        longitude
                );


        // --------------------------------------------------------
        // CURRENT LOCATION TEXT
        // --------------------------------------------------------

        if (tvCurrentMap != null) {

            tvCurrentMap.setText(

                    String.format(
                            Locale.getDefault(),
                            "You are here\n%.6f, %.6f",
                            latitude,
                            longitude
                    )
            );
        }


        // --------------------------------------------------------
        // CURRENT LOCATION MARKER
        // --------------------------------------------------------

        if (mapLibreMap == null) {

            return;
        }


        if (currentLocationMarker != null) {

            currentLocationMarker.remove();
        }


        currentLocationMarker =
                mapLibreMap.addMarker(

                        new MarkerOptions()
                                .position(currentLatLng)
                                .title("You are here")
                );


        // --------------------------------------------------------
        // DISTANCE
        // --------------------------------------------------------

        float[] distanceResult =
                new float[1];


        Location.distanceBetween(

                latitude,
                longitude,

                destinationLat,
                destinationLng,

                distanceResult
        );


        float distanceMeters =
                distanceResult[0];


        // --------------------------------------------------------
        // UPDATE DESTINATION INFORMATION
        // --------------------------------------------------------

        updateDestinationInformation(
                distanceMeters
        );


        // --------------------------------------------------------
        // CAMERA FOLLOWS CURRENT LOCATION
        // --------------------------------------------------------

        if (firstLocationUpdate) {

            mapLibreMap.animateCamera(

                    CameraUpdateFactory
                            .newLatLngZoom(
                                    currentLatLng,
                                    15.0
                            )
            );

            firstLocationUpdate = false;
        }


        // --------------------------------------------------------
        // ROUTE
        // --------------------------------------------------------

        if (lastRoutedLocation == null) {

            requestRoute(
                    latitude,
                    longitude
            );

        } else {

            float movedDistance =
                    lastRoutedLocation.distanceTo(
                            location
                    );

            if (movedDistance >=
                    REROUTE_DISTANCE_METERS) {

                requestRoute(
                        latitude,
                        longitude
                );
            }
        }


        // --------------------------------------------------------
        // DESTINATION REACHED
        // --------------------------------------------------------

        if (distanceMeters <= 50) {

            if (tvMapTitle != null) {

                tvMapTitle.setText(
                        "Destination Reached"
                );
            }
        }
    }


    // ============================================================
    // UPDATE DESTINATION INFORMATION
    // ============================================================

    private void updateDestinationInformation(
            float distanceMeters
    ) {

        if (tvDestinationMap == null) {

            return;
        }


        String distanceText;


        if (distanceMeters >= 1000) {

            distanceText =
                    String.format(
                            Locale.getDefault(),
                            "%.2f km remaining",
                            distanceMeters / 1000.0
                    );

        } else {

            distanceText =
                    String.format(
                            Locale.getDefault(),
                            "%.0f meters remaining",
                            distanceMeters
                    );
        }


        tvDestinationMap.setText(

                "Destination: "
                        + destinationName
                        + "\n"
                        + distanceText
        );
    }


    // ============================================================
    // REQUEST ROAD ROUTE
    // ============================================================

    private void requestRoute(
            double startLat,
            double startLng
    ) {

        if (routeRequestRunning) {

            return;
        }


        routeRequestRunning = true;


        Location routeStart =
                new Location("routeStart");

        routeStart.setLatitude(
                startLat
        );

        routeStart.setLongitude(
                startLng
        );

        lastRoutedLocation =
                routeStart;


        if (tvMapTitle != null) {

            tvMapTitle.setText(
                    "Finding route..."
            );
        }


        new Thread(() -> {

            HttpURLConnection connection =
                    null;


            try {

                String coordinates =

                        startLng
                                + ","
                                + startLat
                                + ";"
                                + destinationLng
                                + ","
                                + destinationLat;


                String urlString =

                        OSRM_URL
                                + coordinates
                                + "?overview=full"
                                + "&geometries=geojson";


                URL url =
                        new URL(
                                urlString
                        );


                connection =
                        (HttpURLConnection)
                                url.openConnection();


                connection.setRequestMethod(
                        "GET"
                );

                connection.setConnectTimeout(
                        15000
                );

                connection.setReadTimeout(
                        15000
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


                JSONObject json =
                        new JSONObject(
                                response.toString()
                        );


                String code =
                        json.optString(
                                "code"
                        );


                if (!"Ok".equals(code)) {

                    runOnUiThread(() -> {

                        routeRequestRunning =
                                false;

                        if (tvMapTitle != null) {

                            tvMapTitle.setText(
                                    "Route unavailable"
                            );
                        }
                    });

                    return;
                }


                JSONArray routes =
                        json.getJSONArray(
                                "routes"
                        );


                if (routes.length() == 0) {

                    runOnUiThread(() -> {

                        routeRequestRunning =
                                false;

                        if (tvMapTitle != null) {

                            tvMapTitle.setText(
                                    "No road route found"
                            );
                        }
                    });

                    return;
                }


                JSONObject route =
                        routes.getJSONObject(0);


                JSONObject geometry =
                        route.getJSONObject(
                                "geometry"
                        );


                String routeGeoJson =
                        geometry.toString();


                double routeDistance =
                        route.optDouble(
                                "distance",
                                0
                        );


                double routeDuration =
                        route.optDouble(
                                "duration",
                                0
                        );


                runOnUiThread(() -> {

                    drawRoute(
                            routeGeoJson
                    );


                    routeRequestRunning =
                            false;


                    if (tvMapTitle != null) {

                        tvMapTitle.setText(
                                journeyActive
                                        ? "Journey Active"
                                        : "Your Journey"
                        );
                    }


                    updateRouteInformation(
                            routeDistance,
                            routeDuration
                    );
                });


            } catch (Exception e) {

                runOnUiThread(() -> {

                    routeRequestRunning =
                            false;


                    if (tvMapTitle != null) {

                        tvMapTitle.setText(
                                "Route unavailable"
                        );
                    }

                    Toast.makeText(
                            this,
                            "Unable to calculate road route",
                            Toast.LENGTH_SHORT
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
    // DRAW ROUTE
    // ============================================================

    private void drawRoute(
            String geometryJson
    ) {

        if (mapLibreMap == null) {

            return;
        }


        Style style =
                mapLibreMap.getStyle();


        if (style == null) {

            return;
        }


        try {

            JSONObject feature =
                    new JSONObject();

            feature.put(
                    "type",
                    "Feature"
            );

            feature.put(
                    "properties",
                    new JSONObject()
            );

            feature.put(
                    "geometry",
                    new JSONObject(
                            geometryJson
                    )
            );


            JSONArray features =
                    new JSONArray();

            features.put(
                    feature
            );


            JSONObject featureCollection =
                    new JSONObject();

            featureCollection.put(
                    "type",
                    "FeatureCollection"
            );

            featureCollection.put(
                    "features",
                    features
            );


            String geoJson =
                    featureCollection.toString();


            GeoJsonSource source =
                    style.getSourceAs(
                            ROUTE_SOURCE_ID
                    );


            if (source == null) {

                source =
                        new GeoJsonSource(
                                ROUTE_SOURCE_ID,
                                geoJson
                        );

                style.addSource(
                        source
                );

            } else {

                source.setGeoJson(
                        geoJson
                );
            }


            /*
             * IMPORTANT:
             *
             * Your MapLibre version uses:
             *
             * getLayerAs(String)
             *
             * It does NOT use:
             *
             * getLayerAs(String, LineLayer.class)
             *
             * Therefore we avoid that incompatible method.
             */

            org.maplibre.android.style.layers.Layer
                    existingLayer =
                    style.getLayer(
                            ROUTE_LAYER_ID
                    );


            if (existingLayer == null) {

                LineLayer routeLayer =
                        new LineLayer(
                                ROUTE_LAYER_ID,
                                ROUTE_SOURCE_ID
                        );


                routeLayer.setProperties(

                        PropertyFactory.lineColor(
                                Color.rgb(
                                        0,
                                        180,
                                        255
                                )
                        ),

                        PropertyFactory.lineWidth(
                                6f
                        ),

                        PropertyFactory.lineOpacity(
                                0.9f
                        ),

                        PropertyFactory.lineCap(
                                Property.LINE_CAP_ROUND
                        ),

                        PropertyFactory.lineJoin(
                                Property.LINE_JOIN_ROUND
                        )
                );


                style.addLayer(
                        routeLayer
                );
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to draw road route",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }


    // ============================================================
    // ROUTE INFORMATION
    // ============================================================

    private void updateRouteInformation(
            double distanceMeters,
            double durationSeconds
    ) {

        if (tvDestinationMap == null) {

            return;
        }


        double distanceKm =
                distanceMeters / 1000.0;


        long totalMinutes =
                Math.round(
                        durationSeconds / 60.0
                );


        long hours =
                totalMinutes / 60;


        long minutes =
                totalMinutes % 60;


        String timeText;


        if (hours > 0) {

            timeText =
                    hours
                            + " hr "
                            + minutes
                            + " min";

        } else {

            timeText =
                    minutes
                            + " min";
        }


        String currentText =
                tvDestinationMap
                        .getText()
                        .toString();


        tvDestinationMap.setText(

                currentText
                        + "\n\n"
                        + "Route distance: "
                        + String.format(
                        Locale.getDefault(),
                        "%.2f km",
                        distanceKm
                )
                        + "\n"
                        + "Travel time: "
                        + timeText
        );
    }


    // ============================================================
    // STOP JOURNEY
    // ============================================================

    private void stopJourney() {

        stopLiveLocationTracking();


        Intent stopIntent =
                new Intent(
                        this,
                        JourneyTrackingService.class
                );


        stopIntent.setAction(
                JourneyTrackingService
                        .ACTION_STOP_JOURNEY
        );


        try {

            startService(
                    stopIntent
            );

        } catch (Exception ignored) {
        }


        journeyActive =
                false;


        if (tvMapTitle != null) {

            tvMapTitle.setText(
                    "Journey Stopped"
            );
        }


        Toast.makeText(
                this,
                "Journey stopped",
                Toast.LENGTH_SHORT
        ).show();


        if (btnStopJourney != null) {

            btnStopJourney.setEnabled(
                    false
            );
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
                requestCode ==
                        LOCATION_PERMISSION_REQUEST
        ) {

            boolean granted =
                    false;


            for (int result : grantResults) {

                if (
                        result ==
                                PackageManager.PERMISSION_GRANTED
                ) {

                    granted = true;

                    break;
                }
            }


            if (granted) {

                startLiveLocationTracking();

            } else {

                Toast.makeText(
                        this,
                        "Location permission is required",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }


    // ============================================================
    // STOP LOCATION TRACKING
    // ============================================================

    private void stopLiveLocationTracking() {

        if (
                fusedLocationClient != null
                        &&
                        locationCallback != null
        ) {

            if (
                    ActivityCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                            ||
                            ActivityCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
            ) {

                fusedLocationClient
                        .removeLocationUpdates(
                                locationCallback
                        );
            }
        }
    }


    // ============================================================
    // MAP LIFECYCLE
    // ============================================================

    @Override
    protected void onStart() {

        super.onStart();

        if (fullMapView != null) {

            fullMapView.onStart();
        }
    }


    @Override
    protected void onResume() {

        super.onResume();

        if (fullMapView != null) {

            fullMapView.onResume();
        }

        if (mapLibreMap != null) {

            startLiveLocationTracking();
        }
    }


    @Override
    protected void onPause() {

        stopLiveLocationTracking();

        if (fullMapView != null) {

            fullMapView.onPause();
        }

        super.onPause();
    }


    @Override
    protected void onStop() {

        if (fullMapView != null) {

            fullMapView.onStop();
        }

        super.onStop();
    }


    @Override
    protected void onDestroy() {

        stopLiveLocationTracking();

        if (fullMapView != null) {

            fullMapView.onDestroy();
        }

        super.onDestroy();
    }


    @Override
    public void onLowMemory() {

        super.onLowMemory();

        if (fullMapView != null) {

            fullMapView.onLowMemory();
        }
    }


    @Override
    protected void onSaveInstanceState(
            @NonNull Bundle outState
    ) {

        super.onSaveInstanceState(
                outState
        );


        if (fullMapView != null) {

            fullMapView.onSaveInstanceState(
                    outState
            );
        }
    }
}