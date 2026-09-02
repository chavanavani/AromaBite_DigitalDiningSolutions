package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText phone;
    private Button loginBtn;
    private TextView registerText;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize views
        phone = findViewById(R.id.phone);
        loginBtn = findViewById(R.id.loginBtn);
        registerText = findViewById(R.id.registerText);

        // Database
        dbHelper = new DatabaseHelper(this);

        // LOGIN
        loginBtn.setOnClickListener(v -> {

            String number = phone.getText().toString().trim();

            if (number.isEmpty()) {
                phone.setError("Enter your mobile number");
                phone.requestFocus();
                return;
            }

            if (number.length() < 10) {
                phone.setError("Enter a valid mobile number");
                phone.requestFocus();
                return;
            }

            // Find registered user
            String name = dbHelper.getNameByPhone(number);

            if (name != null) {

                // Generate 4-digit OTP
                int otp = (int) (Math.random() * 9000) + 1000;

                Intent intent = new Intent(LoginActivity.this, OtpActivity.class);

                intent.putExtra("otp", otp);
                intent.putExtra("username", name);
                intent.putExtra("phone", number);
                intent.putExtra("type", "login");

                startActivity(intent);

            } else {

                Toast.makeText(
                        LoginActivity.this,
                        "No account found. Please create an account first.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        // REGISTER
        registerText.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
        });
    }
}