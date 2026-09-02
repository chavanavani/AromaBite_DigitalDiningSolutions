package com.example.aromabite;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class BookingDetailsActivity extends AppCompatActivity {

    EditText nameInput, phoneInput;
    Button timeBtn, nextBtn;
    ImageView userPhoto; // 📸 show captured image

    int selectedHour = -1, selectedMinute = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_details);

        nameInput = findViewById(R.id.nameInput);
        phoneInput = findViewById(R.id.phoneInput);
        timeBtn = findViewById(R.id.timeBtn);
        nextBtn = findViewById(R.id.nextBtn);
        userPhoto = findViewById(R.id.userPhoto); // ✅ new

        String table = getIntent().getStringExtra("table");

        // 📸 RECEIVE IMAGE FROM FACE SCAN
        Bitmap photo = getIntent().getParcelableExtra("photo");
        if (photo != null) {
            userPhoto.setImageBitmap(photo);
        }

        // ⏰ TIME PICKER
        timeBtn.setOnClickListener(v -> {

            Calendar now = Calendar.getInstance();

            TimePickerDialog dialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {

                        selectedHour = hourOfDay;
                        selectedMinute = minute;

                        // ✅ Better format (07:05)
                        String time = String.format("%02d:%02d", hourOfDay, minute);
                        timeBtn.setText("Time: " + time);
                    },
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE),
                    true);

            dialog.show();
        });

        // 👉 NEXT BUTTON
        nextBtn.setOnClickListener(v -> {

            String name = nameInput.getText().toString().trim();
            String phone = phoneInput.getText().toString().trim();

            // ✅ VALIDATION
            if (name.isEmpty()) {
                nameInput.setError("Enter name");
                return;
            }

            if (phone.isEmpty() || phone.length() < 10) {
                phoneInput.setError("Enter valid phone");
                return;
            }

            if (selectedHour == -1) {
                Toast.makeText(this, "Select time", Toast.LENGTH_SHORT).show();
                return;
            }

            // ⏱ TIME CALCULATION
            Calendar now = Calendar.getInstance();

            Calendar bookingTime = Calendar.getInstance();
            bookingTime.set(Calendar.HOUR_OF_DAY, selectedHour);
            bookingTime.set(Calendar.MINUTE, selectedMinute);

            long diff = bookingTime.getTimeInMillis() - now.getTimeInMillis();
            long minutes = diff / (1000 * 60);

            int extraCharge = 0;

            // ❌ NOT ALLOWED (<30 min)
            if (minutes < 30) {
                Toast.makeText(this, "Booking not allowed within 30 minutes ❌", Toast.LENGTH_LONG).show();
                return;
            }

            // ⚠ EXTRA CHARGE (<1 hr)
            if (minutes < 60) {
                extraCharge = 200;
                Toast.makeText(this, "Extra charges applied ⚠", Toast.LENGTH_SHORT).show();
            }

            // 👉 GO TO BILL PAGE
            Intent intent = new Intent(this, BookingBillActivity.class);

            intent.putExtra("name", name);
            intent.putExtra("phone", phone);
            intent.putExtra("table", table);
            intent.putExtra("time", String.format("%02d:%02d", selectedHour, selectedMinute));
            intent.putExtra("extra", extraCharge);

            startActivity(intent);
        });
    }
}