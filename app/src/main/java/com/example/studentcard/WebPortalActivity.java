package com.example.studentcard;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

/**
 * In-app mini browser powered by Android WebView for accessing the SZABIST website
 * and external web resources with loading progress, error handling, and back navigation.
 */
public class WebPortalActivity extends AppCompatActivity {

    private static final String DEFAULT_URL = "https://szabist-isb.edu.pk";

    private WebView webView;
    private EditText etUrl;
    private ProgressBar progressBar;
    private LinearLayout layoutError;
    private TextView tvErrorDetail;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_portal);

        MaterialToolbar toolbar = findViewById(R.id.toolbarWebPortal);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        webView = findViewById(R.id.webView);
        etUrl = findViewById(R.id.etWebUrl);
        progressBar = findViewById(R.id.progressWeb);
        layoutError = findViewById(R.id.layoutWebError);
        tvErrorDetail = findViewById(R.id.tvWebErrorDetail);

        MaterialButton btnGo = findViewById(R.id.btnWebGo);
        MaterialButton btnReload = findViewById(R.id.btnWebReload);
        MaterialButton btnRetry = findViewById(R.id.btnWebRetry);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false; // Keep all link navigation inside WebView
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                layoutError.setVisibility(View.GONE);
                webView.setVisibility(View.VISIBLE);
                progressBar.setVisibility(View.VISIBLE);
                etUrl.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                if (view.getTitle() != null && !view.getTitle().isEmpty()) {
                    toolbar.setTitle(view.getTitle());
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    progressBar.setVisibility(View.GONE);
                    webView.setVisibility(View.GONE);
                    layoutError.setVisibility(View.VISIBLE);
                    tvErrorDetail.setText("Could not load page (" + error.getDescription() + ").");
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
            }
        });

        btnGo.setOnClickListener(v -> loadEnteredUrl());
        btnReload.setOnClickListener(v -> loadUrl(webView.getUrl() != null ? webView.getUrl() : DEFAULT_URL));
        btnRetry.setOnClickListener(v -> loadEnteredUrl());

        etUrl.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadEnteredUrl();
                return true;
            }
            return false;
        });

        // Support WebView back-history before closing activity
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        etUrl.setText(DEFAULT_URL);
        loadUrl(DEFAULT_URL);
    }

    private void loadEnteredUrl() {
        String raw = etUrl.getText().toString().trim();
        if (raw.isEmpty()) {
            raw = DEFAULT_URL;
        } else if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
            raw = "https://" + raw;
        }
        loadUrl(raw);
    }

    private void loadUrl(String url) {
        if (!ApiClient.isNetworkAvailable(this)) {
            webView.setVisibility(View.GONE);
            layoutError.setVisibility(View.VISIBLE);
            tvErrorDetail.setText("No internet connection detected. Please connect and tap Retry.");
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        layoutError.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
        webView.loadUrl(url);
    }
}
