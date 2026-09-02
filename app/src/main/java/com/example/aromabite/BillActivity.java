package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class BillActivity extends AppCompatActivity {

    private TextView billDetails;
    private TextView timerText;

    private Button cancelBtn;
    private Button completeBtn;
    private Button homeBtn;

    private CountDownTimer timer;

    private final HashMap<String, Integer> itemMap = new HashMap<>();

    private boolean canCancel = true;

    private DatabaseHelper dbHelper;

    private String customerName;
    private String customerPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_bill);

        // --------------------------------
        // FIND VIEWS
        // --------------------------------

        billDetails = findViewById(R.id.billDetails);
        timerText = findViewById(R.id.timerText);

        cancelBtn = findViewById(R.id.cancelBtn);
        completeBtn = findViewById(R.id.completeBtn);
        homeBtn = findViewById(R.id.homeBtn);

        dbHelper = new DatabaseHelper(this);

        // --------------------------------
        // GET CUSTOMER DETAILS
        // --------------------------------

        customerName = getIntent().getStringExtra("name");
        customerPhone = getIntent().getStringExtra("phone");

        if (customerName == null || customerName.trim().isEmpty()) {
            customerName = "Guest";
        }

        if (customerPhone == null || customerPhone.trim().isEmpty()) {
            customerPhone = "Not provided";
        }

        // --------------------------------
        // GET ORDER
        // --------------------------------

        ArrayList<String> orderList =
                getIntent().getStringArrayListExtra("orderList");

        if (orderList == null) {
            orderList = new ArrayList<>();
        }

        // --------------------------------
        // MERGE SAME ITEMS
        // --------------------------------

        for (String item : orderList) {

            if (item == null || item.trim().isEmpty()) {
                continue;
            }

            if (itemMap.containsKey(item)) {

                int oldQuantity = itemMap.get(item);

                if (oldQuantity > 0) {
                    itemMap.put(item, oldQuantity + 1);
                }

            } else {

                itemMap.put(item, 1);
            }
        }

        // --------------------------------
        // GENERATE BILL
        // --------------------------------

        generateBill();

        // --------------------------------
        // START 2 MINUTE TIMER
        // --------------------------------

        startCancelTimer();

        // --------------------------------
        // CANCEL ORDER
        // --------------------------------

        cancelBtn.setOnClickListener(v -> cancelOrder());

        // --------------------------------
        // COMPLETE ORDER
        // --------------------------------

        completeBtn.setOnClickListener(v -> completeOrder());

        // --------------------------------
        // HOME
        // --------------------------------

        homeBtn.setOnClickListener(v -> goHome());
    }

    // =========================================================
    // GENERATE BILL
    // =========================================================

    private void generateBill() {

        StringBuilder bill = new StringBuilder();

        bill.append("AROMABITE\n");
        bill.append("Digital Dining\n");
        bill.append("--------------------------------\n\n");

        bill.append("CUSTOMER DETAILS\n");
        bill.append("Name: ")
                .append(customerName)
                .append("\n");

        bill.append("Phone: ")
                .append(customerPhone)
                .append("\n\n");

        bill.append("YOUR ORDER\n");
        bill.append("--------------------------------\n");

        double subtotal = 0;

        if (itemMap.isEmpty()) {

            bill.append("No items selected.\n");

        } else {

            for (String item : itemMap.keySet()) {

                int quantity = itemMap.get(item);

                int price = getItemPrice(item);

                double itemTotal = quantity * price;

                subtotal += itemTotal;

                bill.append(item)
                        .append("\n");

                bill.append(quantity)
                        .append(" × ₹")
                        .append(price)
                        .append(" = ₹")
                        .append(formatAmount(itemTotal))
                        .append("\n\n");
            }
        }

        // --------------------------------
        // GST
        // --------------------------------

        double gst = subtotal * 0.05;

        double finalTotal = subtotal + gst;

        bill.append("--------------------------------\n");

        bill.append("Subtotal")
                .append("                  ₹")
                .append(formatAmount(subtotal))
                .append("\n");

        bill.append("GST (5%)")
                .append("                  ₹")
                .append(formatAmount(gst))
                .append("\n");

        bill.append("--------------------------------\n");

        bill.append("TOTAL")
                .append("                     ₹")
                .append(formatAmount(finalTotal))
                .append("\n");

        bill.append("--------------------------------\n\n");

        bill.append("Thank you for ordering from\n");
        bill.append("AromaBite ❤️");

        billDetails.setText(bill.toString());
    }

    // =========================================================
    // ITEM PRICE
    // =========================================================

    private int getItemPrice(String item) {

        /*
         * IMPORTANT:
         *
         * Your current OrderActivity sends only the FOOD NAME.
         *
         * Therefore we need a price for every food name here.
         *
         * I have added the prices that are already visible
         * from the menu we worked on.
         *
         * The remaining menu prices should be connected to
         * SectionActivity instead of inventing prices.
         */

        if (item == null) {
            return 0;
        }

        String name = item.trim().toLowerCase(Locale.ROOT);

        // --------------------------------
        // PASTA
        // --------------------------------

        if (name.equals("white sauce pasta")) {
            return 279;
        }

        if (name.equals("red sauce pasta")) {
            return 259;
        }

        if (name.equals("pesto pasta")) {
            return 299;
        }

        if (name.equals("creamy alfredo pasta")) {
            return 319;
        }

        // --------------------------------
        // SALADS
        // --------------------------------

        if (name.equals("garden fresh salad")) {
            return 199;
        }

        if (name.equals("paneer tikka salad")) {
            return 249;
        }

        if (name.equals("mediterranean salad")) {
            return 219;
        }

        if (name.equals("corn & bean salad")) {
            return 219;
        }

        // --------------------------------
        // SIGNATURE ITEMS
        // --------------------------------

        if (name.equals("signature starter")) {
            return 299;
        }

        if (name.equals("signature soup")) {
            return 249;
        }

        if (name.equals("signature salad")) {
            return 269;
        }

        if (name.equals("signature pasta")) {
            return 349;
        }

        if (name.equals("signature chinese")) {
            return 329;
        }

        if (name.equals("signature indian")) {
            return 349;
        }

        if (name.equals("signature rice")) {
            return 329;
        }

        if (name.equals("signature fusion")) {
            return 399;
        }

        /*
         * TEMPORARY FALLBACK
         *
         * Do NOT keep this permanently.
         * Once we connect all prices from SectionActivity,
         * every item will have its real price.
         */

        return 150;
    }

    // =========================================================
    // FORMAT MONEY
    // =========================================================

    private String formatAmount(double amount) {

        if (amount == (long) amount) {
            return String.valueOf((long) amount);
        }

        return String.format(Locale.getDefault(), "%.2f", amount);
    }

    // =========================================================
    // 2 MINUTE CANCEL TIMER
    // =========================================================

    private void startCancelTimer() {

        timer = new CountDownTimer(120000, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

                long seconds =
                        millisUntilFinished / 1000;

                long minutes = seconds / 60;
                long remainingSeconds = seconds % 60;

                String time =
                        String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                minutes,
                                remainingSeconds
                        );

                timerText.setText(
                        "Cancel order within " + time
                );
            }

            @Override
            public void onFinish() {

                timerText.setText(
                        "Cancellation time expired"
                );

                canCancel = false;

                cancelBtn.setEnabled(false);

                cancelBtn.setAlpha(0.5f);
            }

        }.start();
    }

    // =========================================================
    // CANCEL ORDER
    // =========================================================

    private void cancelOrder() {

        if (!canCancel) {

            Toast.makeText(
                    this,
                    "Cancellation time has expired",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (timer != null) {
            timer.cancel();
        }

        Toast.makeText(
                this,
                "Order cancelled",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent =
                new Intent(this, HomeActivity.class);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_NEW_TASK
        );

        startActivity(intent);

        finish();
    }

    // =========================================================
    // COMPLETE ORDER
    // =========================================================

    private void completeOrder() {

        if (itemMap.isEmpty()) {

            Toast.makeText(
                    this,
                    "No items in the order",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String bill =
                billDetails.getText().toString();

        // SAVE TO DATABASE

        dbHelper.insertOrder(bill);

        if (timer != null) {
            timer.cancel();
        }

        canCancel = false;

        Toast.makeText(
                this,
                "Order completed and saved ✔",
                Toast.LENGTH_LONG
        ).show();

        Intent intent =
                new Intent(this, HomeActivity.class);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_NEW_TASK
        );

        startActivity(intent);

        finish();
    }

    // =========================================================
    // HOME
    // =========================================================

    private void goHome() {

        if (timer != null) {
            timer.cancel();
        }

        Intent intent =
                new Intent(this, HomeActivity.class);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_NEW_TASK
        );

        startActivity(intent);

        finish();
    }

    // =========================================================
    // DESTROY
    // =========================================================

    @Override
    protected void onDestroy() {

        if (timer != null) {
            timer.cancel();
        }

        super.onDestroy();
    }
}