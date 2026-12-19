package com.example.studentcard;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Campus Announcements & Cloud Sync screen demonstrating REST API GET/POST
 * with offline-first SQLite caching.
 */
public class AnnouncementsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private AnnouncementAdapter adapter;
    private TextView tvSyncStatus;
    private TextView tvLastSyncTime;
    private TextView tvEmptyAnnouncements;
    private RecyclerView rvAnnouncements;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcements);

        MaterialToolbar toolbar = findViewById(R.id.toolbarAnnouncements);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        tvSyncStatus = findViewById(R.id.tvSyncStatus);
        tvLastSyncTime = findViewById(R.id.tvLastSyncTime);
        tvEmptyAnnouncements = findViewById(R.id.tvEmptyAnnouncements);
        rvAnnouncements = findViewById(R.id.rvAnnouncements);
        progressBar = findViewById(R.id.progressAnnouncements);

        MaterialButton btnSync = findViewById(R.id.btnSyncAnnouncements);
        MaterialButton btnFeedback = findViewById(R.id.btnSendFeedback);

        ArrayList<Announcement> cached = dbHelper.getCachedAnnouncements();
        adapter = new AnnouncementAdapter(cached);
        rvAnnouncements.setLayoutManager(new LinearLayoutManager(this));
        rvAnnouncements.setAdapter(adapter);

        tvLastSyncTime.setText("Last synced: " + sessionManager.getLastSyncTime());
        updateEmptyState();

        btnSync.setOnClickListener(v -> syncFromApi());
        btnFeedback.setOnClickListener(v -> showPostFeedbackDialog());

        // Automatically sync on open if internet is available; otherwise stay in offline SQLite mode
        if (ApiClient.isNetworkAvailable(this)) {
            syncFromApi();
        } else {
            tvSyncStatus.setText("Offline Mode • Showing cached SQLite data");
        }
    }

    private void syncFromApi() {
        if (!ApiClient.isNetworkAvailable(this)) {
            tvSyncStatus.setText("Offline Mode • Showing cached SQLite data");
            Toast.makeText(this, "No internet connection. Using offline SQLite cache.", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        tvSyncStatus.setText("Syncing with server...");

        ApiClient.fetchAnnouncements(new ApiClient.ApiCallback<ArrayList<Announcement>>() {
            @Override
            public void onSuccess(ArrayList<Announcement> result) {
                progressBar.setVisibility(View.GONE);
                dbHelper.saveAnnouncements(result);
                adapter.updateList(result);
                updateEmptyState();

                String now = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(new Date());
                sessionManager.saveLastSyncTime(now);
                tvSyncStatus.setText("Online • Synced " + result.size() + " announcements");
                tvLastSyncTime.setText("Last synced: " + now);
                Toast.makeText(AnnouncementsActivity.this, "Synced & cached in SQLite", Toast.LENGTH_SHORT).show();

                if (getSharedPreferences("portal_prefs", MODE_PRIVATE).getBoolean("notifications_enabled", true)) {
                    NotificationHelper.showNotification(
                            AnnouncementsActivity.this,
                            1002,
                            "Campus Announcements Updated",
                            result.size() + " announcements synced to your portal."
                    );
                }
            }

            @Override
            public void onError(String errorMessage) {
                progressBar.setVisibility(View.GONE);
                tvSyncStatus.setText("Sync failed • Showing cached SQLite data");
                Toast.makeText(AnnouncementsActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showPostFeedbackDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        final EditText etTitle = new EditText(this);
        etTitle.setHint("Subject (e.g., Course Sync / Query)");
        layout.addView(etTitle);

        final EditText etBody = new EditText(this);
        etBody.setHint("Message");
        etBody.setMinLines(2);
        layout.addView(etBody);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Send Portal Feedback (POST)")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Send", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String body = etBody.getText().toString().trim();
                    if (title.isEmpty() || body.isEmpty()) {
                        Toast.makeText(this, "Please enter subject and message", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!ApiClient.isNetworkAvailable(this)) {
                        Toast.makeText(this, "Internet required to send POST request", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    progressBar.setVisibility(View.VISIBLE);
                    ApiClient.sendPortalPost(title, body, 1, new ApiClient.ApiCallback<String>() {
                        @Override
                        public void onSuccess(String responseJson) {
                            progressBar.setVisibility(View.GONE);
                            new MaterialAlertDialogBuilder(AnnouncementsActivity.this)
                                    .setTitle("POST Response (201 Created)")
                                    .setMessage(responseJson)
                                    .setPositiveButton("OK", null)
                                    .show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(AnnouncementsActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }

    private void updateEmptyState() {
        if (adapter.getItemCount() == 0) {
            rvAnnouncements.setVisibility(View.GONE);
            tvEmptyAnnouncements.setVisibility(View.VISIBLE);
        } else {
            rvAnnouncements.setVisibility(View.VISIBLE);
            tvEmptyAnnouncements.setVisibility(View.GONE);
        }
    }
}
