package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ActivityActivity extends AppCompatActivity {

    private TextView statusTitle;
    private TextView statusDescription;
    private TextView orderInfo;

    private TextView step1;
    private TextView step2;
    private TextView step3;
    private TextView step4;
    private TextView step5;

    private Button backBtn;

    private Handler handler = new Handler();

    private int currentStep = 1;

    private Runnable statusRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_activity);

        // --------------------------------
        // INITIALIZE
        // --------------------------------

        statusTitle = findViewById(R.id.statusTitle);
        statusDescription = findViewById(R.id.statusDescription);
        orderInfo = findViewById(R.id.orderInfo);

        step1 = findViewById(R.id.step1);
        step2 = findViewById(R.id.step2);
        step3 = findViewById(R.id.step3);
        step4 = findViewById(R.id.step4);
        step5 = findViewById(R.id.step5);

        backBtn = findViewById(R.id.backBtn);

        // --------------------------------
        // USER DATA
        // --------------------------------

        String name = getIntent().getStringExtra("name");

        if (name == null || name.trim().isEmpty()) {
            name = "Guest";
        }

        orderInfo.setText(
                "Hello " + name + "\n\n" +
                        "Your order is being processed."
        );

        // --------------------------------
        // BACK
        // --------------------------------

        backBtn.setOnClickListener(v -> finish());

        // --------------------------------
        // START PROCESS
        // --------------------------------

        startOrderProcessing();
    }

    // --------------------------------
    // ORDER PROCESSING
    // --------------------------------

    private void startOrderProcessing() {

        showStep(1);

        statusRunnable = new Runnable() {

            @Override
            public void run() {

                if (currentStep < 5) {

                    currentStep++;

                    showStep(currentStep);

                    handler.postDelayed(this, 10000);

                }
            }
        };

        handler.postDelayed(statusRunnable, 10000);
    }

    // --------------------------------
    // SHOW CURRENT STATUS
    // --------------------------------

    private void showStep(int step) {

        // Reset all steps

        step1.setText("○ Order Placed");
        step2.setText("○ Order Confirmed");
        step3.setText("○ Preparing Your Food");
        step4.setText("○ Order Ready");
        step5.setText("○ Completed");

        // Current status

        if (step == 1) {

            step1.setText("● Order Placed");

            statusTitle.setText("Order Placed");
            statusDescription.setText(
                    "Your order has been received."
            );

        } else if (step == 2) {

            step1.setText("✓ Order Placed");
            step2.setText("● Order Confirmed");

            statusTitle.setText("Order Confirmed");
            statusDescription.setText(
                    "AromaBite has confirmed your order."
            );

        } else if (step == 3) {

            step1.setText("✓ Order Placed");
            step2.setText("✓ Order Confirmed");
            step3.setText("● Preparing Your Food");

            statusTitle.setText("Preparing Your Food");
            statusDescription.setText(
                    "Our kitchen is preparing your order."
            );

        } else if (step == 4) {

            step1.setText("✓ Order Placed");
            step2.setText("✓ Order Confirmed");
            step3.setText("✓ Preparing Your Food");
            step4.setText("● Order Ready");

            statusTitle.setText("Order Ready");
            statusDescription.setText(
                    "Your order is ready to be served."
            );

        } else if (step == 5) {

            step1.setText("✓ Order Placed");
            step2.setText("✓ Order Confirmed");
            step3.setText("✓ Preparing Your Food");
            step4.setText("✓ Order Ready");
            step5.setText("● Completed");

            statusTitle.setText("Completed");
            statusDescription.setText(
                    "Your order has been completed. Enjoy your meal! 🍽️"
            );
        }
    }

    @Override
    protected void onDestroy() {

        if (handler != null && statusRunnable != null) {
            handler.removeCallbacks(statusRunnable);
        }

        super.onDestroy();
    }
}