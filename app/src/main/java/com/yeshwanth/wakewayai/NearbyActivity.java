package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * WakeWay AI
 *
 * Nearby Places
 *
 * Categories:
 * Food
 * Hotels
 * Transport
 * Hospitals
 * Petrol Pumps
 * Banks / ATMs
 *
 * Primary source:
 * OpenStreetMap / Overpass
 *
 * Optional second source:
 * Google Places API (New)
 *
 * If Google Places API key is empty,
 * OSM will continue working normally.
 */
public class NearbyActivity extends AppCompatActivity {

    // ============================================================
    // CONSTANTS
    // ============================================================

    private static final int LOCATION_PERMISSION_REQUEST = 5001;

    /*
     * Search up to 15 KM.
     *
     * You can later increase this to:
     *
     * 20000 = 20 KM
     * 25000 = 25 KM
     * 30000 = 30 KM
     */
    private static final int SEARCH_RADIUS_METERS = 15000;

    /*
     * Optional Google Places API key.
     *
     * Leave empty if Google Places is not configured yet.
     *
     * Recommended:
     * Put your real key in strings.xml.
     */
    private static final String GOOGLE_PLACES_API_KEY = "";

    /*
     * Multiple Overpass servers.
     */
    private static final String[] OVERPASS_SERVERS = {

            "https://overpass-api.de/api/interpreter",

            "https://overpass.kumi.systems/api/interpreter",

            "https://overpass.private.coffee/api/interpreter"
    };

    // ============================================================
    // LOCATION
    // ============================================================

    private FusedLocationProviderClient fusedLocationClient;

    private double currentLatitude = 0.0;

    private double currentLongitude = 0.0;

    private boolean locationAvailable = false;

    // ============================================================
    // THREADS
    // ============================================================

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    // ============================================================
    // UI
    // ============================================================

    private TextView tvLocation;

    private TextView tvRadius;

    private TextView tvStatus;

    private TextView tvResultCount;

    private Button btnFood;

    private Button btnHotel;

    private Button btnTransport;

    private Button btnHospital;

    private Button btnPetrol;

    private Button btnBank;

    private Button btnRefresh;

    private Button btnBack;

    private ProgressBar progressBar;

    private LinearLayout resultsContainer;

    // ============================================================
    // CATEGORY
    // ============================================================

    private String currentCategory = "food";

    // ============================================================
    // PLACE MODEL
    // ============================================================

    private static class Place {

        String name;

        String category;

        double latitude;

        double longitude;

        double distanceMeters;

        String source;

        Place(
                String name,
                String category,
                double latitude,
                double longitude,
                double distanceMeters,
                String source
        ) {

            this.name = name;

            this.category = category;

            this.latitude = latitude;

            this.longitude = longitude;

            this.distanceMeters = distanceMeters;

            this.source = source;
        }
    }

    // ============================================================
    // ON CREATE
    // ============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_nearby);

        initViews();

        fusedLocationClient =
                LocationServices
                        .getFusedLocationProviderClient(this);

        setupClickListeners();

        checkLocationPermission();
    }

    // ============================================================
    // INITIALIZE VIEWS
    // ============================================================

    private void initViews() {

        tvLocation =
                findViewById(R.id.tv_location);

        tvRadius =
                findViewById(R.id.tv_radius);

        tvStatus =
                findViewById(R.id.tv_status);

        tvResultCount =
                findViewById(R.id.tv_result_count);

        btnFood =
                findViewById(R.id.btn_food);

        btnHotel =
                findViewById(R.id.btn_hotel);

        btnTransport =
                findViewById(R.id.btn_transport);

        btnHospital =
                findViewById(R.id.btn_hospital);

        btnPetrol =
                findViewById(R.id.btn_petrol);

        btnBank =
                findViewById(R.id.btn_bank);

        btnRefresh =
                findViewById(R.id.btn_refresh);

        btnBack =
                findViewById(R.id.btn_back);

        progressBar =
                findViewById(R.id.progress_bar);

        resultsContainer =
                findViewById(
                        R.id.nearby_results_container
                );

        tvRadius.setText(
                "Search radius: "
                        + (SEARCH_RADIUS_METERS / 1000)
                        + " km"
        );

        tvStatus.setText(
                "Getting your current location..."
        );

        tvResultCount.setText(
                "0 places found"
        );

        updateButtonState();
    }

    // ============================================================
    // CLICK LISTENERS
    // ============================================================

    private void setupClickListeners() {

        btnFood.setOnClickListener(v -> {

            currentCategory = "food";

            updateButtonState();

            searchNearby("food");
        });

        btnHotel.setOnClickListener(v -> {

            currentCategory = "hotel";

            updateButtonState();

            searchNearby("hotel");
        });

        btnTransport.setOnClickListener(v -> {

            currentCategory = "transport";

            updateButtonState();

            searchNearby("transport");
        });

        btnHospital.setOnClickListener(v -> {

            currentCategory = "hospital";

            updateButtonState();

            searchNearby("hospital");
        });

        btnPetrol.setOnClickListener(v -> {

            currentCategory = "petrol";

            updateButtonState();

            searchNearby("petrol");
        });

        btnBank.setOnClickListener(v -> {

            currentCategory = "bank";

            updateButtonState();

            searchNearby("bank");
        });

        btnRefresh.setOnClickListener(v -> {

            getCurrentLocationAndSearch();
        });

        btnBack.setOnClickListener(v -> {

            finish();
        });
    }

    // ============================================================
    // BUTTON STATE
    // ============================================================

    private void updateButtonState() {

        setButtonAlpha(
                btnFood,
                "food"
        );

        setButtonAlpha(
                btnHotel,
                "hotel"
        );

        setButtonAlpha(
                btnTransport,
                "transport"
        );

        setButtonAlpha(
                btnHospital,
                "hospital"
        );

        setButtonAlpha(
                btnPetrol,
                "petrol"
        );

        setButtonAlpha(
                btnBank,
                "bank"
        );
    }

    private void setButtonAlpha(
            Button button,
            String category
    ) {

        if (button == null) {

            return;
        }

        button.setAlpha(
                currentCategory.equals(category)
                        ? 1.0f
                        : 0.65f
        );
    }

    // ============================================================
    // LOCATION PERMISSION
    // ============================================================

    private void checkLocationPermission() {

        if (
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                )
                        == PackageManager.PERMISSION_GRANTED
        ) {

            getCurrentLocationAndSearch();

        } else {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST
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
                requestCode
                        == LOCATION_PERMISSION_REQUEST
        ) {

            if (
                    grantResults.length > 0
                            &&
                            grantResults[0]
                                    == PackageManager.PERMISSION_GRANTED
            ) {

                getCurrentLocationAndSearch();

            } else {

                tvStatus.setText(
                        "Location permission is required."
                );

                Toast.makeText(
                        this,
                        "Please allow location permission.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // ============================================================
    // GET LOCATION
    // ============================================================

    private void getCurrentLocationAndSearch() {

        if (
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                )
                        != PackageManager.PERMISSION_GRANTED
        ) {

            checkLocationPermission();

            return;
        }

        showLoading(
                "Finding your current location..."
        );

        fusedLocationClient
                .getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        setCurrentLocation(
                                location
                        );

                    } else {

                        requestFreshLocation();
                    }
                })
                .addOnFailureListener(e -> {

                    requestFreshLocation();
                });
    }

    // ============================================================
    // FRESH LOCATION
    // ============================================================

    private void requestFreshLocation() {

        if (
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                )
                        != PackageManager.PERMISSION_GRANTED
        ) {

            return;
        }

        fusedLocationClient
                .getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        null
                )
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        setCurrentLocation(
                                location
                        );

                    } else {

                        hideLoading();

                        tvStatus.setText(
                                "Unable to get your location."
                        );

                        Toast.makeText(
                                this,
                                "Turn ON GPS and try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    hideLoading();

                    tvStatus.setText(
                            "Location error. Please try again."
                    );
                });
    }

    // ============================================================
    // SET LOCATION
    // ============================================================

    private void setCurrentLocation(
            Location location
    ) {

        currentLatitude =
                location.getLatitude();

        currentLongitude =
                location.getLongitude();

        locationAvailable = true;

        tvLocation.setText(
                String.format(
                        Locale.US,
                        "Current location: %.6f, %.6f",
                        currentLatitude,
                        currentLongitude
                )
        );

        searchNearby(
                currentCategory
        );
    }

    // ============================================================
    // MAIN SEARCH
    // ============================================================

    private void searchNearby(
            String category
    ) {

        if (!locationAvailable) {

            getCurrentLocationAndSearch();

            return;
        }

        showLoading(
                "Searching nearby "
                        + getCategoryDisplayName(
                        category
                )
                        + "..."
        );

        resultsContainer.removeAllViews();

        tvResultCount.setText(
                "Searching..."
        );

        executor.execute(() -> {

            ArrayList<Place> places =
                    new ArrayList<>();

            /*
             * ----------------------------------------------------
             * SOURCE 1: OPENSTREETMAP
             * ----------------------------------------------------
             */

            ArrayList<Place> osmPlaces =
                    searchOpenStreetMap(
                            category
                    );

            places.addAll(osmPlaces);

            /*
             * ----------------------------------------------------
             * SOURCE 2: GOOGLE PLACES
             *
             * Only runs if an API key was configured.
             * ----------------------------------------------------
             */

            if (
                    GOOGLE_PLACES_API_KEY != null
                            &&
                            !GOOGLE_PLACES_API_KEY
                                    .trim()
                                    .isEmpty()
            ) {

                ArrayList<Place> googlePlaces =
                        searchGooglePlaces(
                                category
                        );

                places.addAll(
                        googlePlaces
                );
            }

            /*
             * Remove duplicates.
             */

            ArrayList<Place> uniquePlaces =
                    removeDuplicates(
                            places
                    );

            /*
             * Sort nearest first.
             */

            Collections.sort(
                    uniquePlaces,
                    new Comparator<Place>() {

                        @Override
                        public int compare(
                                Place a,
                                Place b
                        ) {

                            return Double.compare(
                                    a.distanceMeters,
                                    b.distanceMeters
                            );
                        }
                    }
            );

            mainHandler.post(() -> {

                hideLoading();

                displayResults(
                        uniquePlaces,
                        category
                );
            });
        });
    }

    // ============================================================
    // OPENSTREETMAP SEARCH
    // ============================================================

    private ArrayList<Place> searchOpenStreetMap(
            String category
    ) {

        ArrayList<Place> allPlaces =
                new ArrayList<>();

        String query =
                buildOverpassQuery(
                        category
                );

        for (
                String server :
                OVERPASS_SERVERS
        ) {

            try {

                String encodedQuery =
                        URLEncoder.encode(
                                query,
                                "UTF-8"
                        );

                String requestUrl =
                        server
                                + "?data="
                                + encodedQuery;

                String response =
                        downloadGet(
                                requestUrl
                        );

                if (
                        response != null
                                &&
                                response.length() > 10
                ) {

                    ArrayList<Place> parsed =
                            parseOverpassResponse(
                                    response,
                                    category
                            );

                    allPlaces.addAll(
                            parsed
                    );

                    /*
                     * If we received results,
                     * stop using other servers.
                     */

                    if (!parsed.isEmpty()) {

                        break;
                    }
                }

            } catch (Exception ignored) {

                // Try next server.
            }
        }

        return removeDuplicates(
                allPlaces
        );
    }

    // ============================================================
    // OVERPASS QUERY
    // ============================================================

    private String buildOverpassQuery(
            String category
    ) {

        StringBuilder query =
                new StringBuilder();

        query.append(
                "[out:json][timeout:50];("
        );

        String radius =
                String.valueOf(
                        SEARCH_RADIUS_METERS
                );

        /*
         * ========================================================
         * FOOD
         * ========================================================
         */

        if (
                category.equals("food")
        ) {

            addNwr(
                    query,
                    "amenity",
                    "restaurant",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "cafe",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "fast_food",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "food_court",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "ice_cream",
                    radius
            );

            addNwr(
                    query,
                    "shop",
                    "bakery",
                    radius
            );

            addNwr(
                    query,
                    "shop",
                    "pastry",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "pub",
                    radius
            );
        }

        /*
         * ========================================================
         * HOTEL
         * ========================================================
         */

        else if (
                category.equals("hotel")
        ) {

            addNwr(
                    query,
                    "tourism",
                    "hotel",
                    radius
            );

            addNwr(
                    query,
                    "tourism",
                    "guest_house",
                    radius
            );

            addNwr(
                    query,
                    "tourism",
                    "hostel",
                    radius
            );

            addNwr(
                    query,
                    "tourism",
                    "motel",
                    radius
            );

            addNwr(
                    query,
                    "tourism",
                    "apartment",
                    radius
            );

            addNwr(
                    query,
                    "tourism",
                    "resort",
                    radius
            );

            addNwr(
                    query,
                    "building",
                    "hotel",
                    radius
            );
        }

        /*
         * ========================================================
         * TRANSPORT
         * ========================================================
         */

        else if (
                category.equals("transport")
        ) {

            addNwr(
                    query,
                    "highway",
                    "bus_stop",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "bus_station",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "taxi",
                    radius
            );

            addNwr(
                    query,
                    "public_transport",
                    "station",
                    radius
            );

            addNwr(
                    query,
                    "public_transport",
                    "platform",
                    radius
            );

            addNwr(
                    query,
                    "railway",
                    "station",
                    radius
            );

            addNwr(
                    query,
                    "railway",
                    "halt",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "ferry_terminal",
                    radius
            );
        }

        /*
         * ========================================================
         * HOSPITAL
         * ========================================================
         */

        else if (
                category.equals("hospital")
        ) {

            addNwr(
                    query,
                    "amenity",
                    "hospital",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "clinic",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "doctors",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "pharmacy",
                    radius
            );

            addNwr(
                    query,
                    "healthcare",
                    "hospital",
                    radius
            );

            addNwr(
                    query,
                    "healthcare",
                    "clinic",
                    radius
            );
        }

        /*
         * ========================================================
         * PETROL
         * ========================================================
         */

        else if (
                category.equals("petrol")
        ) {

            addNwr(
                    query,
                    "amenity",
                    "fuel",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "charging_station",
                    radius
            );
        }

        /*
         * ========================================================
         * BANK / ATM
         * ========================================================
         */

        else if (
                category.equals("bank")
        ) {

            addNwr(
                    query,
                    "amenity",
                    "bank",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "atm",
                    radius
            );

            addNwr(
                    query,
                    "amenity",
                    "bureau_de_change",
                    radius
            );
        }

        query.append(
                ");out center tags;"
        );

        return query.toString();
    }

    // ============================================================
    // ADD OSM QUERY PART
    // ============================================================

    private void addNwr(
            StringBuilder query,
            String key,
            String value,
            String radius
    ) {

        query.append(
                "nwr[\""
                        + key
                        + "\"=\""
                        + value
                        + "\"]"
                        + "(around:"
                        + radius
                        + ","
                        + currentLatitude
                        + ","
                        + currentLongitude
                        + ");"
        );
    }

    // ============================================================
    // GOOGLE PLACES SEARCH
    // ============================================================

    private ArrayList<Place> searchGooglePlaces(
            String category
    ) {

        ArrayList<Place> places =
                new ArrayList<>();

        try {

            String requestUrl =
                    "https://places.googleapis.com/v1/places:searchNearby";

            HttpURLConnection connection =
                    (HttpURLConnection)
                            new URL(
                                    requestUrl
                            ).openConnection();

            connection.setRequestMethod(
                    "POST"
            );

            connection.setConnectTimeout(
                    15000
            );

            connection.setReadTimeout(
                    30000
            );

            connection.setDoOutput(
                    true
            );

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "X-Goog-Api-Key",
                    GOOGLE_PLACES_API_KEY
            );

            connection.setRequestProperty(
                    "X-Goog-FieldMask",
                    "places.displayName,"
                            + "places.location,"
                            + "places.types"
            );

            JSONArray includedTypes =
                    new JSONArray();

            addGoogleTypes(
                    includedTypes,
                    category
            );

            JSONObject location =
                    new JSONObject();

            location.put(
                    "latitude",
                    currentLatitude
            );

            location.put(
                    "longitude",
                    currentLongitude
            );

            JSONObject circle =
                    new JSONObject();

            circle.put(
                    "center",
                    location
            );

            circle.put(
                    "radius",
                    (double)
                            SEARCH_RADIUS_METERS
            );

            JSONObject body =
                    new JSONObject();

            body.put(
                    "includedTypes",
                    includedTypes
            );

            body.put(
                    "maxResultCount",
                    20
            );

            body.put(
                    "locationRestriction",
                    new JSONObject()
                            .put(
                                    "circle",
                                    circle
                            )
            );

            OutputStream outputStream =
                    connection.getOutputStream();

            outputStream.write(
                    body.toString()
                            .getBytes(
                                    StandardCharsets.UTF_8
                            )
            );

            outputStream.close();

            int responseCode =
                    connection.getResponseCode();

            if (
                    responseCode < 200
                            ||
                            responseCode >= 300
            ) {

                connection.disconnect();

                return places;
            }

            String response =
                    readStream(
                            connection.getInputStream()
                    );

            connection.disconnect();

            if (response == null) {

                return places;
            }

            JSONObject root =
                    new JSONObject(
                            response
                    );

            JSONArray googlePlaces =
                    root.optJSONArray(
                            "places"
                    );

            if (googlePlaces == null) {

                return places;
            }

            for (
                    int i = 0;
                    i < googlePlaces.length();
                    i++
            ) {

                JSONObject place =
                        googlePlaces
                                .optJSONObject(i);

                if (place == null) {

                    continue;
                }

                JSONObject displayName =
                        place.optJSONObject(
                                "displayName"
                        );

                JSONObject placeLocation =
                        place.optJSONObject(
                                "location"
                        );

                if (
                        displayName == null
                                ||
                                placeLocation == null
                ) {

                    continue;
                }

                String name =
                        displayName.optString(
                                "text",
                                ""
                        ).trim();

                double latitude =
                        placeLocation.optDouble(
                                "latitude",
                                0
                        );

                double longitude =
                        placeLocation.optDouble(
                                "longitude",
                                0
                        );

                if (
                        name.isEmpty()
                                ||
                                latitude == 0
                                ||
                                longitude == 0
                ) {

                    continue;
                }

                float[] distance =
                        new float[1];

                Location.distanceBetween(
                        currentLatitude,
                        currentLongitude,
                        latitude,
                        longitude,
                        distance
                );

                places.add(
                        new Place(
                                name,
                                getCategoryDisplayName(
                                        category
                                ),
                                latitude,
                                longitude,
                                distance[0],
                                "Google Places"
                        )
                );
            }

        } catch (Exception ignored) {

            // Google Places is optional.
        }

        return places;
    }

    // ============================================================
    // GOOGLE TYPES
    // ============================================================

    private void addGoogleTypes(
            JSONArray array,
            String category
    ) throws Exception {

        if (
                category.equals("food")
        ) {

            array.put("restaurant");

            array.put("cafe");

            array.put("fast_food_restaurant");

            array.put("bakery");

            return;
        }

        if (
                category.equals("hotel")
        ) {

            array.put("hotel");

            return;
        }

        if (
                category.equals("transport")
        ) {

            array.put("bus_station");

            array.put("train_station");

            array.put("taxi_stand");

            return;
        }

        if (
                category.equals("hospital")
        ) {

            array.put("hospital");

            array.put("medical_clinic");

            array.put("pharmacy");

            return;
        }

        if (
                category.equals("petrol")
        ) {

            array.put("gas_station");

            return;
        }

        if (
                category.equals("bank")
        ) {

            array.put("bank");

            array.put("atm");
        }
    }

    // ============================================================
    // READ STREAM
    // ============================================================

    private String readStream(
            InputStream inputStream
    ) {

        try {

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    inputStream
                            )
                    );

            StringBuilder result =
                    new StringBuilder();

            String line;

            while (
                    (line =
                            reader.readLine())
                            != null
            ) {

                result.append(
                        line
                );
            }

            reader.close();

            return result.toString();

        } catch (Exception e) {

            return null;
        }
    }

    // ============================================================
    // DOWNLOAD GET
    // ============================================================

    private String downloadGet(
            String requestUrl
    ) {

        HttpURLConnection connection =
                null;

        try {

            URL url =
                    new URL(
                            requestUrl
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
                    40000
            );

            connection.setRequestProperty(
                    "User-Agent",
                    "WakeWayAI/1.0 Android"
            );

            int responseCode =
                    connection.getResponseCode();

            if (
                    responseCode < 200
                            ||
                            responseCode >= 300
            ) {

                return null;
            }

            return readStream(
                    connection.getInputStream()
            );

        } catch (Exception e) {

            return null;

        } finally {

            if (connection != null) {

                connection.disconnect();
            }
        }
    }

    // ============================================================
    // PARSE OSM
    // ============================================================

    private ArrayList<Place> parseOverpassResponse(
            String response,
            String category
    ) {

        ArrayList<Place> places =
                new ArrayList<>();

        try {

            JSONObject root =
                    new JSONObject(
                            response
                    );

            JSONArray elements =
                    root.optJSONArray(
                            "elements"
                    );

            if (elements == null) {

                return places;
            }

            for (
                    int i = 0;
                    i < elements.length();
                    i++
            ) {

                JSONObject element =
                        elements.optJSONObject(i);

                if (element == null) {

                    continue;
                }

                JSONObject tags =
                        element.optJSONObject(
                                "tags"
                        );

                if (tags == null) {

                    continue;
                }

                String name =
                        tags.optString(
                                "name",
                                ""
                        ).trim();

                if (name.isEmpty()) {

                    name =
                            tags.optString(
                                    "official_name",
                                    ""
                            ).trim();
                }

                if (name.isEmpty()) {

                    name =
                            tags.optString(
                                    "brand",
                                    ""
                            ).trim();
                }

                if (name.isEmpty()) {

                    continue;
                }

                double latitude =
                        element.optDouble(
                                "lat",
                                0
                        );

                double longitude =
                        element.optDouble(
                                "lon",
                                0
                        );

                /*
                 * Ways and relations use center.
                 */

                if (
                        latitude == 0
                                ||
                                longitude == 0
                ) {

                    JSONObject center =
                            element.optJSONObject(
                                    "center"
                            );

                    if (center != null) {

                        latitude =
                                center.optDouble(
                                        "lat",
                                        0
                                );

                        longitude =
                                center.optDouble(
                                        "lon",
                                        0
                                );
                    }
                }

                if (
                        latitude == 0
                                ||
                                longitude == 0
                ) {

                    continue;
                }

                float[] distance =
                        new float[1];

                Location.distanceBetween(
                        currentLatitude,
                        currentLongitude,
                        latitude,
                        longitude,
                        distance
                );

                places.add(
                        new Place(
                                name,
                                getCategoryDisplayName(
                                        category
                                ),
                                latitude,
                                longitude,
                                distance[0],
                                "OpenStreetMap"
                        )
                );
            }

        } catch (Exception ignored) {

        }

        return places;
    }

    // ============================================================
    // REMOVE DUPLICATES
    // ============================================================

    private ArrayList<Place> removeDuplicates(
            ArrayList<Place> input
    ) {

        ArrayList<Place> output =
                new ArrayList<>();

        Set<String> seen =
                new HashSet<>();

        for (Place place : input) {

            String key =
                    place.name
                            .trim()
                            .toLowerCase(Locale.ROOT)
                            + "|"
                            + String.format(
                            Locale.US,
                            "%.4f",
                            place.latitude
                    )
                            + "|"
                            + String.format(
                            Locale.US,
                            "%.4f",
                            place.longitude
                    );

            if (!seen.contains(key)) {

                seen.add(key);

                output.add(place);
            }
        }

        return output;
    }

    // ============================================================
    // DISPLAY RESULTS
    // ============================================================

    private void displayResults(
            ArrayList<Place> places,
            String category
    ) {

        resultsContainer.removeAllViews();

        if (
                places == null
                        ||
                        places.isEmpty()
        ) {

            tvResultCount.setText(
                    "0 places found"
            );

            tvStatus.setText(
                    "No mapped "
                            + getCategoryDisplayName(
                            category
                    )
                            + " found within "
                            + (SEARCH_RADIUS_METERS / 1000)
                            + " km."
            );

            addNoResultsMessage(
                    category
            );

            return;
        }

        tvResultCount.setText(
                places.size()
                        + " places found"
        );

        tvStatus.setText(
                "Nearby "
                        + getCategoryDisplayName(
                        category
                )
                        + " found"
        );

        for (Place place : places) {

            addPlaceCard(
                    place
            );
        }
    }

    // ============================================================
    // ADD PLACE CARD
    // ============================================================

    private void addPlaceCard(
            Place place
    ) {

        LinearLayout card =
                new LinearLayout(this);

        card.setOrientation(
                LinearLayout.VERTICAL
        );

        card.setPadding(
                28,
                24,
                28,
                24
        );

        card.setBackgroundColor(
                0xFF141B2D
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                0,
                0,
                0,
                18
        );

        card.setLayoutParams(
                cardParams
        );

        /*
         * NAME
         */

        TextView name =
                new TextView(this);

        name.setText(
                place.name
        );

        name.setTextSize(
                19
        );

        name.setTextColor(
                0xFFFFFFFF
        );

        name.setGravity(
                Gravity.START
        );

        name.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        card.addView(
                name
        );

        /*
         * CATEGORY
         */

        TextView category =
                new TextView(this);

        category.setText(
                place.category
        );

        category.setTextSize(
                14
        );

        category.setTextColor(
                0xFF63C5FF
        );

        LinearLayout.LayoutParams categoryParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        categoryParams.setMargins(
                0,
                8,
                0,
                4
        );

        category.setLayoutParams(
                categoryParams
        );

        card.addView(
                category
        );

        /*
         * DISTANCE
         */

        TextView distance =
                new TextView(this);

        distance.setText(
                formatDistance(
                        place.distanceMeters
                )
        );

        distance.setTextSize(
                14
        );

        distance.setTextColor(
                0xFFB8C1D1
        );

        card.addView(
                distance
        );

        /*
         * SOURCE
         */

        TextView source =
                new TextView(this);

        source.setText(
                "Source: "
                        + place.source
        );

        source.setTextSize(
                12
        );

        source.setTextColor(
                0xFF8995AA
        );

        LinearLayout.LayoutParams sourceParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        sourceParams.setMargins(
                0,
                6,
                0,
                0
        );

        source.setLayoutParams(
                sourceParams
        );

        card.addView(
                source
        );

        /*
         * MAP BUTTON
         */

        Button mapButton =
                new Button(this);

        mapButton.setText(
                "Open in Maps"
        );

        mapButton.setTextSize(
                14
        );

        /*
         * IMPORTANT:
         *
         * Correct Android method:
         *
         * setAllCaps(false)
         *
         * NOT setTextAllCaps(false)
         */

        mapButton.setAllCaps(
                false
        );

        LinearLayout.LayoutParams mapParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        mapParams.setMargins(
                0,
                16,
                0,
                0
        );

        mapButton.setLayoutParams(
                mapParams
        );

        mapButton.setOnClickListener(
                v -> openInMaps(place)
        );

        card.addView(
                mapButton
        );

        /*
         * WHOLE CARD
         */

        card.setOnClickListener(
                v -> openInMaps(place)
        );

        resultsContainer.addView(
                card
        );
    }

    // ============================================================
    // NO RESULTS
    // ============================================================

    private void addNoResultsMessage(
            String category
    ) {

        TextView message =
                new TextView(this);

        message.setText(
                "No "
                        + getCategoryDisplayName(
                        category
                )
                        + " were found in the map database.\n\n"
                        + "Try Refresh or increase the search radius."
        );

        message.setTextSize(
                16
        );

        message.setTextColor(
                0xFFB8C1D1
        );

        message.setGravity(
                Gravity.CENTER
        );

        message.setPadding(
                30,
                50,
                30,
                50
        );

        resultsContainer.addView(
                message
        );
    }

    // ============================================================
    // FORMAT DISTANCE
    // ============================================================

    private String formatDistance(
            double meters
    ) {

        if (meters < 1000) {

            return String.format(
                    Locale.US,
                    "%.0f m away",
                    meters
            );
        }

        return String.format(
                Locale.US,
                "%.2f km away",
                meters / 1000.0
        );
    }

    // ============================================================
    // OPEN GOOGLE MAPS
    // ============================================================

    private void openInMaps(
            Place place
    ) {

        Uri uri =
                Uri.parse(
                        "geo:"
                                + place.latitude
                                + ","
                                + place.longitude
                                + "?q="
                                + Uri.encode(
                                place.name
                        )
                );

        Intent intent =
                new Intent(
                        Intent.ACTION_VIEW,
                        uri
                );

        intent.setPackage(
                "com.google.android.apps.maps"
        );

        try {

            startActivity(
                    intent
            );

        } catch (Exception e) {

            Uri browserUri =
                    Uri.parse(
                            "https://www.google.com/maps/search/?api=1&query="
                                    + place.latitude
                                    + ","
                                    + place.longitude
                    );

            startActivity(
                    new Intent(
                            Intent.ACTION_VIEW,
                            browserUri
                    )
            );
        }
    }

    // ============================================================
    // CATEGORY NAME
    // ============================================================

    private String getCategoryDisplayName(
            String category
    ) {

        if (category == null) {

            return "places";
        }

        switch (category) {

            case "food":

                return "Food & Restaurants";

            case "hotel":

                return "Hotels";

            case "transport":

                return "Transport";

            case "hospital":

                return "Hospitals";

            case "petrol":

                return "Petrol Pumps";

            case "bank":

                return "Banks & ATMs";

            default:

                return "Places";
        }
    }

    // ============================================================
    // LOADING
    // ============================================================

    private void showLoading(
            String message
    ) {

        tvStatus.setText(
                message
        );

        progressBar.setVisibility(
                View.VISIBLE
        );

        btnFood.setEnabled(false);

        btnHotel.setEnabled(false);

        btnTransport.setEnabled(false);

        btnHospital.setEnabled(false);

        btnPetrol.setEnabled(false);

        btnBank.setEnabled(false);

        btnRefresh.setEnabled(false);
    }

    // ============================================================
    // HIDE LOADING
    // ============================================================

    private void hideLoading() {

        progressBar.setVisibility(
                View.GONE
        );

        btnFood.setEnabled(true);

        btnHotel.setEnabled(true);

        btnTransport.setEnabled(true);

        btnHospital.setEnabled(true);

        btnPetrol.setEnabled(true);

        btnBank.setEnabled(true);

        btnRefresh.setEnabled(true);
    }

    // ============================================================
    // DESTROY
    // ============================================================

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (executor != null) {

            executor.shutdownNow();
        }
    }
}