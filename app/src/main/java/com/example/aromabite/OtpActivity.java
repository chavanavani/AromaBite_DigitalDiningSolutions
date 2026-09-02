package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class OtpActivity extends AppCompatActivity {

    private EditText otpInput;
    private Button verifyBtn;
    private TextView showOtp;
    private TextView phoneText;
    private TextView resendText;
    private TextView changeNumberText;

    private int generatedOtp;

    private String name;
    private String phone;
    private String type;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        // Initialize views
        otpInput = findViewById(R.id.otpInput);
        verifyBtn = findViewById(R.id.verifyBtn);
        showOtp = findViewById(R.id.showOtp);
        phoneText = findViewById(R.id.phoneText);
        resendText = findViewById(R.id.resendText);
        changeNumberText = findViewById(R.id.changeNumberText);

        // Database
        dbHelper = new DatabaseHelper(this);

        // Get data from previous screen
        generatedOtp = getIntent().getIntExtra("otp", 0);
        name = getIntent().getStringExtra("username");
        phone = getIntent().getStringExtra("phone");
        type = getIntent().getStringExtra("type");

        // Display phone number
        if (phone != null) {
            phoneText.setText("+91 " + phone);
        }

        // DEMO OTP
        // Keep this during development/testing.
        showOtp.setText("Demo OTP: " + generatedOtp);

        // VERIFY OTP
        verifyBtn.setOnClickListener(v -> {

            String enteredOtp = otpInput.getText().toString().trim();

            if (enteredOtp.isEmpty()) {

                otpInput.setError("Enter OTP");
                otpInput.requestFocus();
                return;
            }

            if (enteredOtp.length() != 4) {

                otpInput.setError("Enter 4-digit OTP");
                otpInput.requestFocus();
                return;
            }

            if (enteredOtp.equals(String.valueOf(generatedOtp))) {

                // REGISTER NEW USER
                if ("register".equals(type)) {

                    dbHelper.insertUser(name, phone);

                    Toast.makeText(
                            OtpActivity.this,
                            "Account created successfully!",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                // Open Dashboard
                Intent intent = new Intent(
                        OtpActivity.this,
                        HomeActivity.class
                );

                intent.putExtra("name", name);
                intent.putExtra("phone", phone);

                startActivity(intent);

                // Prevent returning to OTP screen
                finish();

            } else {

                Toast.makeText(
                        OtpActivity.this,
                        "Incorrect OTP. Please try again.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // RESEND OTP
        resendText.setOnClickListener(v -> {

            generatedOtp = (int) (Math.random() * 9000) + 1000;

            showOtp.setText("Demo OTP: " + generatedOtp);

            Toast.makeText(
                    OtpActivity.this,
                    "New OTP generated.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // CHANGE NUMBER
        changeNumberText.setOnClickListener(v -> {
            finish();
        });
    }
}