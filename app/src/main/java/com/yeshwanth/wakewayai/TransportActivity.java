package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TransportActivity extends AppCompatActivity {

    // =========================================================
    // UI
    // =========================================================

    private ImageView btnBack;

    private EditText etDestination;

    private LinearLayout optionBus;
    private LinearLayout optionCab;
    private LinearLayout optionAuto;
    private LinearLayout optionTrain;

    private TextView tvSelectedTransport;

    private Button btnContinue;


    // =========================================================
    // TRANSPORT
    // =========================================================

    private String selectedTransport = "Bus";


    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_transport);

        initializeViews();

        setupClickListeners();

        selectTransport("Bus");
    }


    // =========================================================
    // INITIALIZE VIEWS
    // =========================================================

    private void initializeViews() {

        btnBack = findViewById(R.id.btn_back);

        etDestination = findViewById(R.id.et_destination);

        optionBus = findViewById(R.id.option_bus);

        optionCab = findViewById(R.id.option_cab);

        optionAuto = findViewById(R.id.option_auto);

        optionTrain = findViewById(R.id.option_train);

        tvSelectedTransport =
                findViewById(R.id.tv_selected_transport);

        btnContinue =
                findViewById(R.id.btn_continue);
    }


    // =========================================================
    // CLICK LISTENERS
    // =========================================================

    private void setupClickListeners() {

        // BACK
        if (btnBack != null) {

            btnBack.setOnClickListener(v -> finish());
        }


        // BUS
        if (optionBus != null) {

            optionBus.setOnClickListener(v ->
                    selectTransport("Bus"));
        }


        // CAB
        if (optionCab != null) {

            optionCab.setOnClickListener(v ->
                    selectTransport("Cab"));
        }


        // AUTO
        if (optionAuto != null) {

            optionAuto.setOnClickListener(v ->
                    selectTransport("Auto"));
        }


        // TRAIN
        if (optionTrain != null) {

            optionTrain.setOnClickListener(v ->
                    selectTransport("Train"));
        }


        // CONTINUE
        if (btnContinue != null) {

            btnContinue.setOnClickListener(v ->
                    continueToBooking());
        }
    }


    // =========================================================
    // SELECT TRANSPORT
    // =========================================================

    private void selectTransport(String transport) {

        selectedTransport = transport;

        if (tvSelectedTransport != null) {

            tvSelectedTransport.setText(
                    "Selected: " + transport
            );
        }

        resetTransportCards();

        LinearLayout selectedCard = null;

        switch (transport) {

            case "Bus":
                selectedCard = optionBus;
                break;

            case "Cab":
                selectedCard = optionCab;
                break;

            case "Auto":
                selectedCard = optionAuto;
                break;

            case "Train":
                selectedCard = optionTrain;
                break;
        }


        if (selectedCard != null) {

            selectedCard.setAlpha(1.0f);

            selectedCard.setScaleX(1.03f);

            selectedCard.setScaleY(1.03f);
        }
    }


    // =========================================================
    // RESET TRANSPORT CARDS
    // =========================================================

    private void resetTransportCards() {

        resetCard(optionBus);

        resetCard(optionCab);

        resetCard(optionAuto);

        resetCard(optionTrain);
    }


    private void resetCard(LinearLayout card) {

        if (card != null) {

            card.setAlpha(0.65f);

            card.setScaleX(1.0f);

            card.setScaleY(1.0f);
        }
    }


    // =========================================================
    // CONTINUE
    // =========================================================

    private void continueToBooking() {

        String destination =
                etDestination
                        .getText()
                        .toString()
                        .trim();


        // -----------------------------------------------------
        // DESTINATION REQUIRED
        // -----------------------------------------------------

        if (destination.isEmpty()) {

            etDestination.setError(
                    "Enter your destination"
            );

            etDestination.requestFocus();

            Toast.makeText(
                    this,
                    "Enter the place you want to travel to",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }


        // -----------------------------------------------------
        // CONFIRM
        // -----------------------------------------------------

        Toast.makeText(
                this,
                selectedTransport
                        + " booking for "
                        + destination,
                Toast.LENGTH_SHORT
        ).show();


        // -----------------------------------------------------
        // OPEN SELECTED SERVICE
        // -----------------------------------------------------

        switch (selectedTransport) {

            case "Bus":

                openWebsite(
                        "https://www.redbus.in/"
                );

                break;


            case "Cab":

                openWebsite(
                        "https://www.rapido.bike/"
                );

                break;


            case "Auto":

                openWebsite(
                        "https://www.rapido.bike/"
                );

                break;


            case "Train":

                openWebsite(
                        "https://www.irctc.co.in/nget/train-search"
                );

                break;
        }
    }


    // =========================================================
    // OPEN BOOKING WEBSITE
    // =========================================================

    private void openWebsite(String websiteUrl) {

        try {

            Intent intent =
                    new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(websiteUrl)
                    );

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    this,
                    "No browser or booking application found",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to open booking service",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}