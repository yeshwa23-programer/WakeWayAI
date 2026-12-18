package com.yeshwanth.wakewayai;

import com.yeshwanth.wakewayai.R;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private TextView tvPercent;
    private View progressFill;

    private int progress = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {

            if (progress <= 100) {

                // Show percentage
                tvPercent.setText(
                        getString(R.string.splash_percent, progress)
                );

                // Increase progress bar
                float scale = progress / 100f;
                progressFill.setScaleX(scale);

                progress++;

                // Update every 25 milliseconds
                handler.postDelayed(this, 25);

            } else {

                // Loading completed
                openLogin();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash);

        tvPercent = findViewById(R.id.tv_percent);
        progressFill = findViewById(R.id.progress_fill);

        // Start progress
        progressFill.setPivotX(0f);
        progressFill.setScaleX(0f);

        handler.post(progressRunnable);
    }

    private void openLogin() {

        Intent intent = new Intent(
                SplashActivity.this,
                LoginActivity.class
        );

        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        handler.removeCallbacks(progressRunnable);
    }
}