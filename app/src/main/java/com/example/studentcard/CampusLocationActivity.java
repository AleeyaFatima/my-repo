package com.example.studentcard;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

/**
 * Campus Location screen displaying SZABIST Islamabad Campus coordinates,
 * an interactive map preview, and a Google Maps directions launcher.
 */
public class CampusLocationActivity extends AppCompatActivity {

    private static final double CAMPUS_LAT = 33.6815;
    private static final double CAMPUS_LNG = 73.0637;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus_location);

        MaterialToolbar toolbar = findViewById(R.id.toolbarCampusLocation);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        MaterialButton btnDirections = findViewById(R.id.btnOpenMapsDirections);
        btnDirections.setOnClickListener(v -> openGoogleMapsDirections());

        WebView mapWebView = findViewById(R.id.webViewCampusMap);
        WebSettings settings = mapWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        mapWebView.setWebViewClient(new WebViewClient());

        String osmUrl = "https://www.openstreetmap.org/export/embed.html?bbox=73.0550%2C33.6750%2C73.0720%2C33.6880&layer=mapnik&marker="
                + CAMPUS_LAT + "%2C" + CAMPUS_LNG;
        mapWebView.loadUrl(osmUrl);
    }

    private void openGoogleMapsDirections() {
        Uri gmmIntentUri = Uri.parse("geo:" + CAMPUS_LAT + "," + CAMPUS_LNG + "?q=SZABIST+Islamabad+Campus");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            // Fallback to browser Google Maps if Maps app is not installed
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + CAMPUS_LAT + "," + CAMPUS_LNG);
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }
}
