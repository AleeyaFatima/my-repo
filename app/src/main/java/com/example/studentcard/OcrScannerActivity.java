package com.example.studentcard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/**
 * Student Document Scanner powered by Google ML Kit Text Recognition (on-device OCR).
 */
public class OcrScannerActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private TextView tvResult;
    private ProgressBar progressBar;
    private TextRecognizer textRecognizer;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    processImageUri(uri);
                }
            });

    private final ActivityResultLauncher<Void> capturePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    ivPreview.setImageBitmap(bitmap);
                    runTextRecognition(InputImage.fromBitmap(bitmap, 0));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr_scanner);

        MaterialToolbar toolbar = findViewById(R.id.toolbarOcr);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        ivPreview = findViewById(R.id.ivOcrPreview);
        tvResult = findViewById(R.id.tvOcrResult);
        progressBar = findViewById(R.id.progressOcr);

        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        MaterialButton btnPick = findViewById(R.id.btnPickImage);
        MaterialButton btnCamera = findViewById(R.id.btnCapturePhoto);
        MaterialButton btnSample = findViewById(R.id.btnSampleOcr);
        MaterialButton btnCopy = findViewById(R.id.btnCopyOcr);

        btnPick.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnCamera.setOnClickListener(v -> capturePhotoLauncher.launch(null));
        btnSample.setOnClickListener(v -> testWithSampleDocument());

        btnCopy.setOnClickListener(v -> {
            String text = tvResult.getText().toString();
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("OCR Text", text));
                Toast.makeText(this, "Extracted text copied", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void processImageUri(Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
            ivPreview.setImageBitmap(bitmap);
            runTextRecognition(InputImage.fromBitmap(bitmap, 0));
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void testWithSampleDocument() {
        Bitmap sample = Bitmap.createBitmap(900, 420, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(sample);
        canvas.drawColor(Color.WHITE);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.rgb(15, 56, 117));
        paint.setTextSize(38f);
        paint.setFakeBoldText(true);
        canvas.drawText("SZABIST ISLAMABAD", 40, 75, paint);

        paint.setColor(Color.BLACK);
        paint.setFakeBoldText(false);
        paint.setTextSize(30f);
        canvas.drawText("Student: Aleeya Fatima", 40, 145, paint);
        canvas.drawText("Reg No: 24108108", 40, 200, paint);
        canvas.drawText("Program: BS AI - Section 5A", 40, 255, paint);
        canvas.drawText("Course: AIC 4713 Mobile App Dev", 40, 310, paint);

        ivPreview.setImageBitmap(sample);
        runTextRecognition(InputImage.fromBitmap(sample, 0));
    }

    private void runTextRecognition(InputImage image) {
        progressBar.setVisibility(View.VISIBLE);
        tvResult.setText("Recognizing text...");

        textRecognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    progressBar.setVisibility(View.GONE);
                    String extracted = visionText.getText().trim();
                    if (extracted.isEmpty()) {
                        tvResult.setText("No text detected in this image.");
                    } else {
                        tvResult.setText(extracted);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    tvResult.setText("OCR Error: " + e.getMessage());
                    Toast.makeText(this, "OCR failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (textRecognizer != null) {
            textRecognizer.close();
        }
    }
}
