package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SafetyActivity extends AppCompatActivity {

    private Button btnBack;
    private Button btnEmergency;
    private Button btnShareLocation;
    private Button btnSafetyTips;

    private TextView tvSafetyStatus;
    private TextView tvLocationStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_safety);

        // =====================================================
        // FIND VIEWS
        // =====================================================

        btnBack = findViewById(R.id.btn_back);
        btnEmergency = findViewById(R.id.btn_emergency);
        btnShareLocation = findViewById(R.id.btn_share_location);
        btnSafetyTips = findViewById(R.id.btn_safety_tips);

        tvSafetyStatus = findViewById(R.id.tv_safety_status);
        tvLocationStatus = findViewById(R.id.tv_location_status);


        // =====================================================
        // BACK BUTTON
        // =====================================================

        btnBack.setOnClickListener(v -> finish());


        // =====================================================
        // EMERGENCY BUTTON
        // =====================================================

        btnEmergency.setOnClickListener(v -> openEmergencyDialer());


        // =====================================================
        // SHARE LOCATION
        // =====================================================

        btnShareLocation.setOnClickListener(v -> shareLocation());


        // =====================================================
        // SAFETY TIPS
        // =====================================================

        btnSafetyTips.setOnClickListener(v -> showSafetyTips());


        // =====================================================
        // INITIAL STATUS
        // =====================================================

        tvSafetyStatus.setText(
                "Safety assistance is ready"
        );

        tvLocationStatus.setText(
                "Use the options below when you need help."
        );
    }


    // =========================================================
    // EMERGENCY DIALER
    // =========================================================

    private void openEmergencyDialer() {

        try {

            Intent intent = new Intent(
                    Intent.ACTION_DIAL
            );

            intent.setData(
                    Uri.parse("tel:112")
            );

            startActivity(intent);

            tvSafetyStatus.setText(
                    "Emergency dialer opened"
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to open emergency dialer",
                    Toast.LENGTH_LONG
            ).show();
        }
    }


    // =========================================================
    // SHARE LOCATION
    // =========================================================

    private void shareLocation() {

        String message =
                "I am using WakeWay AI and I may need assistance. "
                        + "Please check my current location.";

        try {

            Intent shareIntent =
                    new Intent(
                            Intent.ACTION_SEND
                    );

            shareIntent.setType(
                    "text/plain"
            );

            shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    message
            );

            startActivity(
                    Intent.createChooser(
                            shareIntent,
                            "Share safety message"
                    )
            );

            tvLocationStatus.setText(
                    "Safety message ready to share"
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to open sharing options",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }


    // =========================================================
    // SAFETY TIPS
    // =========================================================

    private void showSafetyTips() {

        String tips =
                "• Keep your phone charged.\n\n"
                        + "• Keep location services enabled during travel.\n\n"
                        + "• Share your travel plans with someone you trust.\n\n"
                        + "• Stay aware of your surroundings.\n\n"
                        + "• Avoid unfamiliar isolated areas when possible.\n\n"
                        + "• If you feel unsafe, contact emergency services.";

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Travel Safety Tips")
                .setMessage(tips)
                .setPositiveButton(
                        "OK",
                        null
                )
                .show();
    }
}