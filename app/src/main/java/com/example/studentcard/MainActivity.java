package com.example.studentcard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private MaterialCheckBox cbRememberMe;
    private MaterialButton btnLogin;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        // Initialize UI Elements
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        TextView forgot = findViewById(R.id.tvForgotPassword);
        TextView register = findViewById(R.id.tvRegister);

        // Restore Remember Me preference & saved username
        if (sessionManager.isRememberMeEnabled()) {
            cbRememberMe.setChecked(true);
            String savedUser = sessionManager.getSavedUsername();
            if (!savedUser.isEmpty()) {
                etUsername.setText(savedUser);
            }
        }

        // Navigate to Forgot Password screen
        forgot.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class));
        });

        // Navigate to Register screen
        register.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, RegisterActivity.class));
        });

        // Login authentication action
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter both Username and Password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Verify credentials for Aleeya Fatima
            if ((username.equalsIgnoreCase("Aleeya Fatima") || username.equalsIgnoreCase("Aleya Fatima"))
                    && (password.equals("aleeya27") || password.equals("aleya27"))) {
                sessionManager.saveLoginSession("Aleeya Fatima", cbRememberMe.isChecked());
                Toast.makeText(MainActivity.this, "Login Successful! Welcome Aleeya Fatima", Toast.LENGTH_SHORT).show();

                // Navigate to Dashboard (Main Screen) after successful login
                Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                intent.putExtra("STUDENT_NAME", "Aleeya Fatima");
                intent.putExtra("REG_NO", "24108108");
                intent.putExtra("UNI_NAME", "SZABIST ISLAMABAD");
                intent.putExtra("FATHER_NAME", "Muhammad Altaf Khan");
                intent.putExtra("PROGRAM", "BS AI (Artificial Intelligence)");
                intent.putExtra("PHONE", sessionManager.getPhone("0301-6668865"));
                intent.putExtra("EMERGENCY_PHONE", sessionManager.getEmergencyPhone("0345-5633510"));
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(MainActivity.this, "Invalid credentials! Use 'Aleeya Fatima' and 'aleeya27'", Toast.LENGTH_LONG).show();
            }
        });
    }
}
