package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText fullName;
    private EditText phone;
    private Button registerBtn;
    private TextView loginText;
    private TextView backText;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize views
        fullName = findViewById(R.id.fullName);
        phone = findViewById(R.id.phone);
        registerBtn = findViewById(R.id.registerBtn);
        loginText = findViewById(R.id.loginText);
        backText = findViewById(R.id.backText);

        // Database
        dbHelper = new DatabaseHelper(this);

        // CREATE ACCOUNT
        registerBtn.setOnClickListener(v -> {

            String name = fullName.getText().toString().trim();
            String number = phone.getText().toString().trim();

            // Validate name
            if (name.isEmpty()) {
                fullName.setError("Enter your full name");
                fullName.requestFocus();
                return;
            }

            // Validate phone
            if (number.isEmpty()) {
                phone.setError("Enter your mobile number");
                phone.requestFocus();
                return;
            }

            // Validate phone length
            if (number.length() != 10) {
                phone.setError("Enter a valid 10-digit mobile number");
                phone.requestFocus();
                return;
            }

            // Check whether user already exists
            if (dbHelper.userExists(number)) {

                Toast.makeText(
                        RegisterActivity.this,
                        "This mobile number is already registered.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            // Generate 4-digit OTP
            int otp = (int) (Math.random() * 9000) + 1000;

            // Open OTP screen
            Intent intent = new Intent(
                    RegisterActivity.this,
                    OtpActivity.class
            );

            intent.putExtra("otp", otp);
            intent.putExtra("username", name);
            intent.putExtra("phone", number);
            intent.putExtra("type", "register");

            startActivity(intent);
        });

        // SIGN IN
        loginText.setOnClickListener(v -> {
            finish();
        });

        // BACK
        backText.setOnClickListener(v -> {
            finish();
        });
    }
}