package com.example.studentcard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize UI Elements
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileProgram = findViewById(R.id.tvProfileProgram);
        TextView tvProfileRegNo = findViewById(R.id.tvProfileRegNo);
        TextView tvProfileFatherName = findViewById(R.id.tvProfileFatherName);
        TextView tvProfileUni = findViewById(R.id.tvProfileUni);
        TextView tvProfilePhone = findViewById(R.id.tvProfilePhone);
        TextView tvProfileEmergency = findViewById(R.id.tvProfileEmergency);
        MaterialButton btnEditProfile = findViewById(R.id.btnEditProfile);
        MaterialButton btnBackToDashboard = findViewById(R.id.btnBackToDashboard);

        SessionManager sessionManager = new SessionManager(this);

        // Retrieve passed student data
        String name = getIntent().getStringExtra("STUDENT_NAME");
        String regNo = getIntent().getStringExtra("REG_NO");
        String uniName = getIntent().getStringExtra("UNI_NAME");
        String fatherName = getIntent().getStringExtra("FATHER_NAME");
        String program = getIntent().getStringExtra("PROGRAM");
        String phone = sessionManager.getPhone(getIntent().getStringExtra("PHONE") != null
                ? getIntent().getStringExtra("PHONE") : "0301-6668865");
        String emergencyPhone = sessionManager.getEmergencyPhone(getIntent().getStringExtra("EMERGENCY_PHONE") != null
                ? getIntent().getStringExtra("EMERGENCY_PHONE") : "0345-5633510");

        // Set data to views
        tvProfileName.setText(name != null ? name : "Aleeya Fatima");
        tvProfileProgram.setText(program != null ? program : "BS AI (Artificial Intelligence)");
        tvProfileRegNo.setText(regNo != null ? regNo : "24108108");
        tvProfileFatherName.setText(fatherName != null ? fatherName : "Muhammad Altaf Khan");
        tvProfileUni.setText(uniName != null ? uniName : "SZABIST ISLAMABAD");
        tvProfilePhone.setText(phone);
        tvProfileEmergency.setText(emergencyPhone);

        // Edit Profile click event
        btnEditProfile.setOnClickListener(v -> {
            android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
            layout.setOrientation(android.widget.LinearLayout.VERTICAL);
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            layout.setPadding(pad, pad, pad, 0);

            final android.widget.EditText etPhone = new android.widget.EditText(this);
            etPhone.setHint("Student Contact");
            etPhone.setText(tvProfilePhone.getText());
            layout.addView(etPhone);

            final android.widget.EditText etEmergency = new android.widget.EditText(this);
            etEmergency.setHint("Emergency Contact");
            etEmergency.setText(tvProfileEmergency.getText());
            layout.addView(etEmergency);

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Edit Contact Information")
                    .setView(layout)
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Save", (dialog, which) -> {
                        String newPhone = etPhone.getText().toString().trim();
                        String newEmergency = etEmergency.getText().toString().trim();
                        String updatedPhone = !newPhone.isEmpty() ? newPhone : tvProfilePhone.getText().toString();
                        String updatedEmergency = !newEmergency.isEmpty() ? newEmergency : tvProfileEmergency.getText().toString();
                        tvProfilePhone.setText(updatedPhone);
                        tvProfileEmergency.setText(updatedEmergency);
                        sessionManager.saveContactInfo(updatedPhone, updatedEmergency);
                        Toast.makeText(this, "Profile updated & saved", Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });

        // Back to Dashboard
        btnBackToDashboard.setOnClickListener(v -> finish());

        // Logout → clear session and go back to Login
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                sessionManager.clearSession();
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }
}
