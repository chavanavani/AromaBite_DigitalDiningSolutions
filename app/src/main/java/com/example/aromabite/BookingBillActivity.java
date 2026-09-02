package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class BookingBillActivity extends AppCompatActivity {

    TextView billText;
    Button confirmBtn, cancelBtn, homeBtn;

    int baseCharge = 500;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_bill);

        billText = findViewById(R.id.billText);
        confirmBtn = findViewById(R.id.confirmBtn);
        cancelBtn = findViewById(R.id.cancelBtn);
        homeBtn = findViewById(R.id.homeBtn);

        dbHelper = new DatabaseHelper(this);

        // 🔥 FIX: USE TEMP VARIABLES
        String nameTemp = getIntent().getStringExtra("name");
        String phoneTemp = getIntent().getStringExtra("phone");
        String tableTemp = getIntent().getStringExtra("table");
        String timeTemp = getIntent().getStringExtra("time");
        int extra = getIntent().getIntExtra("extra", 0);

        // 🔥 FINAL VARIABLES (NO ERROR NOW)
        final String name = (nameTemp == null) ? "" : nameTemp;
        final String phone = (phoneTemp == null) ? "" : phoneTemp;
        final String table = (tableTemp == null) ? "" : tableTemp;
        final String time = (timeTemp == null) ? "" : timeTemp;

        final int total = baseCharge + extra;

        // 🧾 BILL
        String bill =
                "🍽️ AROMABITE BOOKING BILL\n\n" +
                        "Name: " + name + "\n" +
                        "Phone: " + phone + "\n" +
                        "Table: " + table + "\n" +
                        "Time: " + time + "\n\n" +
                        "----------------------\n" +
                        "Base Charge: ₹" + baseCharge + "\n" +
                        "Extra Charge: ₹" + extra + "\n" +
                        "----------------------\n" +
                        "TOTAL: ₹" + total;

        billText.setText(bill);

        // ✅ CONFIRM
        confirmBtn.setOnClickListener(v -> {

            dbHelper.insertBooking(
                    name,
                    phone,
                    table,
                    time,
                    "₹" + total
            );

            Toast.makeText(this, "Table Booked & Saved ✔", Toast.LENGTH_LONG).show();

            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        // ❌ CANCEL
        cancelBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Booking Cancelled ❌", Toast.LENGTH_SHORT).show();
            finish();
        });

        // 🏠 HOME
        homeBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });
    }
}