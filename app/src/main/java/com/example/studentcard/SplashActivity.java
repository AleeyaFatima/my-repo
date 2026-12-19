package com.example.studentcard;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SessionManager sessionManager = new SessionManager(this);
        AppCompatDelegate.setDefaultNightMode(
                sessionManager.isDarkModeEnabled()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Show splash for 2.5 seconds, then route to Dashboard (if Remember Me active) or Login
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent nextIntent;
            if (sessionManager.isLoggedIn() && sessionManager.isRememberMeEnabled()) {
                nextIntent = new Intent(SplashActivity.this, DashboardActivity.class);
                nextIntent.putExtra("STUDENT_NAME", "Aleeya Fatima");
                nextIntent.putExtra("REG_NO", "24108108");
                nextIntent.putExtra("UNI_NAME", "SZABIST ISLAMABAD");
                nextIntent.putExtra("FATHER_NAME", "Muhammad Altaf Khan");
                nextIntent.putExtra("PROGRAM", "BS AI (Artificial Intelligence)");
                nextIntent.putExtra("PHONE", sessionManager.getPhone("0301-6668865"));
                nextIntent.putExtra("EMERGENCY_PHONE", sessionManager.getEmergencyPhone("0345-5633510"));
            } else {
                nextIntent = new Intent(SplashActivity.this, MainActivity.class);
            }
            startActivity(nextIntent);
            finish(); // Close splash so user can't go back to it
        }, 2500);
    }
}
