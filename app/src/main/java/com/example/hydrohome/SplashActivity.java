package com.example.hydrohome;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashActivity - the first screen of HydroHome Delivery.
 * Shows the logo and company name for 2.5 seconds,
 * then opens the login screen (MainActivity).
 */
public class SplashActivity extends AppCompatActivity {

    // How long the splash screen stays visible (in milliseconds)
    private static final int SPLASH_DELAY = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);


        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // close splash so the Back button does not return to it
        }, SPLASH_DELAY);
    }
}
