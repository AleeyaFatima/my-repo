package com.example.studentcard;

import android.Manifest;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

/**
 * Portal Settings screen allowing theme, notification, course reset, and demo notification testing.
 */
public class SettingsActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    sendDemoNotification();
                } else {
                    Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSettings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("portal_prefs", MODE_PRIVATE);

        SwitchMaterial switchDarkMode = findViewById(R.id.switchDarkMode);
        SwitchMaterial switchNotifications = findViewById(R.id.switchNotifications);
        SwitchMaterial switchCourseAlerts = findViewById(R.id.switchCourseAlerts);
        MaterialButton btnResetCourses = findViewById(R.id.btnResetCourses);
        MaterialButton btnTestNotification = findViewById(R.id.btnTestNotification);

        switchDarkMode.setChecked(prefs.getBoolean("dark_mode", false));
        switchNotifications.setChecked(prefs.getBoolean("notifications_enabled", true));
        switchCourseAlerts.setChecked(prefs.getBoolean("course_alerts", true));

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("notifications_enabled", isChecked).apply();
            Toast.makeText(this, isChecked ? "Notifications enabled" : "Notifications disabled", Toast.LENGTH_SHORT).show();
        });

        switchCourseAlerts.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("course_alerts", isChecked).apply();
            Toast.makeText(this, isChecked ? "Exam & attendance alerts enabled" : "Alerts disabled", Toast.LENGTH_SHORT).show();
        });

        btnResetCourses.setOnClickListener(v -> {
            new DatabaseHelper(this).restoreDefaultCourses();
            Toast.makeText(this, "Default course list restored in SQLite", Toast.LENGTH_SHORT).show();
        });

        btnTestNotification.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && !NotificationHelper.hasNotificationPermission(this)) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                sendDemoNotification();
            }
        });
    }

    private void sendDemoNotification() {
        NotificationHelper.showNotification(
                this,
                1001,
                "SZABIST Portal Alert",
                "Fall 2026 BSAI 5A: Results and course updates are now available."
        );
        Toast.makeText(this, "Notification sent!", Toast.LENGTH_SHORT).show();
    }
}
