package com.example.aromabite;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TableSelectionActivity extends AppCompatActivity {

    GridLayout tableGrid;

    TextView welcomeTable;
    TextView selectedTableText;

    Button continueBtn;

    Button selectedButton = null;

    String selectedTable = "";

    String name;
    String phone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_table_selection);

        // =====================================
        // GET USER DATA
        // =====================================

        name = getIntent().getStringExtra("name");
        phone = getIntent().getStringExtra("phone");

        if (name == null || name.trim().isEmpty()) {
            name = "Guest";
        }

        if (phone == null) {
            phone = "";
        }


        // =====================================
        // INITIALIZE VIEWS
        // =====================================

        tableGrid = findViewById(R.id.tableGrid);

        welcomeTable = findViewById(R.id.welcomeTable);

        selectedTableText =
                findViewById(R.id.selectedTableText);

        continueBtn =
                findViewById(R.id.continueBtn);


        // =====================================
        // WELCOME MESSAGE
        // =====================================

        welcomeTable.setText("Welcome, " + name);


        // =====================================
        // CREATE TABLES
        // =====================================

        createTables();


        // =====================================
        // CONTINUE BUTTON
        // =====================================

        continueBtn.setOnClickListener(v -> {

            if (selectedTable.isEmpty()) {
                return;
            }

            Intent intent = new Intent(
                    TableSelectionActivity.this,
                    TableConfirmationActivity.class
            );

            intent.putExtra("table", selectedTable);
            intent.putExtra("name", name);
            intent.putExtra("phone", phone);

            startActivity(intent);
        });
    }


    // =====================================================
    // CREATE RESTAURANT TABLES
    // =====================================================

    private void createTables() {

        tableGrid.removeAllViews();

        /*
         * For the first version we use fixed availability.
         *
         * Later we can connect this to SQLite so that
         * occupied tables come from the database.
         */

        String[] tableNumbers = {
                "T01", "T02",
                "T03", "T04",
                "T05", "T06",
                "T07", "T08",
                "T09", "T10",
                "T11", "T12"
        };


        // Example occupied tables
        boolean[] occupied = {
                false, true,
                false, false,
                true, false,
                false, true,
                false, false,
                true, false
        };


        for (int i = 0; i < tableNumbers.length; i++) {

            String tableNumber = tableNumbers[i];

            boolean isOccupied = occupied[i];


            // =========================================
            // TABLE BUTTON
            // =========================================

            Button tableButton = new Button(this);

            tableButton.setText(tableNumber);

            tableButton.setTextSize(15);

            tableButton.setTextColor(Color.WHITE);

            tableButton.setGravity(Gravity.CENTER);

            tableButton.setAllCaps(false);


            // =========================================
            // TABLE SIZE
            // =========================================

            GridLayout.LayoutParams params =
                    new GridLayout.LayoutParams();

            params.width = 0;

            params.height = 105;

            params.columnSpec =
                    GridLayout.spec(
                            GridLayout.UNDEFINED,
                            1f
                    );

            params.setMargins(
                    8,
                    8,
                    8,
                    8
            );

            tableButton.setLayoutParams(params);


            // =========================================
            // OCCUPIED TABLE
            // =========================================

            if (isOccupied) {

                tableButton.setEnabled(false);

                tableButton.setText(
                        tableNumber + "\nOccupied"
                );

                tableButton.setTextColor(
                        Color.parseColor("#FFFFFF")
                );

                tableButton.setBackground(
                        createRoundedBackground(
                                "#D97A6A",
                                18
                        )
                );

            }

            // =========================================
            // AVAILABLE TABLE
            // =========================================

            else {

                tableButton.setText(
                        tableNumber + "\nAvailable"
                );

                tableButton.setBackground(
                        createRoundedBackground(
                                "#6FAF78",
                                18
                        )
                );


                // =====================================
                // TABLE CLICK
                // =====================================

                tableButton.setOnClickListener(v -> {

                    // Reset previous selection

                    if (selectedButton != null) {

                        String previousText =
                                selectedButton
                                        .getText()
                                        .toString()
                                        .split("\n")[0];

                        selectedButton.setText(
                                previousText + "\nAvailable"
                        );

                        selectedButton.setBackground(
                                createRoundedBackground(
                                        "#6FAF78",
                                        18
                                )
                        );
                    }


                    // =================================
                    // SELECT CURRENT TABLE
                    // =================================

                    tableButton.setText(
                            tableNumber + "\nSelected"
                    );

                    tableButton.setBackground(
                            createRoundedBackground(
                                    "#C96B3B",
                                    18
                            )
                    );

                    selectedButton = tableButton;

                    selectedTable = tableNumber;


                    // =================================
                    // UPDATE SELECTION PANEL
                    // =================================

                    selectedTableText.setText(
                            "Table " +
                                    tableNumber +
                                    " selected"
                    );

                    selectedTableText.setTextColor(
                            Color.parseColor("#C96B3B")
                    );

                    selectedTableText.setTextSize(16);

                    selectedTableText.setTypeface(
                            null,
                            android.graphics.Typeface.BOLD
                    );


                    // =================================
                    // ENABLE CONTINUE
                    // =================================

                    continueBtn.setEnabled(true);

                    continueBtn.setAlpha(1.0f);
                });
            }


            // =========================================
            // ADD TABLE TO GRID
            // =========================================

            tableGrid.addView(tableButton);
        }
    }


    // =====================================================
    // ROUNDED TABLE BACKGROUND
    // =====================================================

    private GradientDrawable createRoundedBackground(
            String color,
            int radius
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(
                Color.parseColor(color)
        );

        drawable.setCornerRadius(radius);

        return drawable;
    }
}