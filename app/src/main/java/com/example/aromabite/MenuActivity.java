package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class MenuActivity extends AppCompatActivity {

    private Button btnStarters;
    private Button btnSoups;
    private Button btnSalads;
    private Button btnPasta;
    private Button btnChinese;
    private Button btnIndian;
    private Button btnRice;
    private Button btnDesserts;
    private Button btnDrinks;
    private Button btnFusion;
    private Button btnBreads;

    private TextView viewAllSignatures;
    private TextView goToOrder;
    private TextView cartIcon;
    private TextView itemsCount;

    // =========================================================
    // COMMON ORDER LIST
    // =========================================================

    private ArrayList<String> orderList =
            new ArrayList<>();

    // =========================================================
    // PRICE MAP
    // =========================================================

    private HashMap<String, Integer> priceMap =
            new HashMap<>();

    // =========================================================
    // CUSTOMER DETAILS
    // =========================================================

    private String name = "";
    private String phone = "";

    // =========================================================
    // SECTION ACTIVITY RESULT
    // =========================================================

    private ActivityResultLauncher<Intent> sectionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode()
                                == RESULT_OK
                                && result.getData() != null) {

                            Intent data =
                                    result.getData();

                            // ---------------------------------
                            // GET UPDATED ORDER LIST
                            // ---------------------------------

                            ArrayList<String> updatedList =
                                    data.getStringArrayListExtra(
                                            "orderList"
                                    );

                            if (updatedList != null) {

                                orderList.clear();

                                orderList.addAll(
                                        updatedList
                                );
                            }

                            // ---------------------------------
                            // GET UPDATED PRICE MAP
                            // ---------------------------------

                            HashMap<String, Integer>
                                    updatedPrices =
                                    (HashMap<String, Integer>)
                                            data.getSerializableExtra(
                                                    "priceMap"
                                            );

                            if (updatedPrices != null) {

                                priceMap.clear();

                                priceMap.putAll(
                                        updatedPrices
                                );
                            }

                            // ---------------------------------
                            // GET CUSTOMER DETAILS
                            // ---------------------------------

                            String returnedName =
                                    data.getStringExtra(
                                            "name"
                                    );

                            String returnedPhone =
                                    data.getStringExtra(
                                            "phone"
                                    );

                            if (returnedName != null) {
                                name = returnedName;
                            }

                            if (returnedPhone != null) {
                                phone = returnedPhone;
                            }

                            updateOrderCount();
                        }
                    }
            );

    // =========================================================
    // ORDER ACTIVITY RESULT
    // =========================================================

    private ActivityResultLauncher<Intent> orderLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode()
                                == RESULT_OK
                                && result.getData() != null) {

                            Intent data =
                                    result.getData();

                            ArrayList<String> updatedList =
                                    data.getStringArrayListExtra(
                                            "orderList"
                                    );

                            if (updatedList != null) {

                                orderList.clear();

                                orderList.addAll(
                                        updatedList
                                );
                            }

                            HashMap<String, Integer>
                                    updatedPrices =
                                    (HashMap<String, Integer>)
                                            data.getSerializableExtra(
                                                    "priceMap"
                                            );

                            if (updatedPrices != null) {

                                priceMap.clear();

                                priceMap.putAll(
                                        updatedPrices
                                );
                            }

                            updateOrderCount();
                        }
                    }
            );

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_menu
        );

        // ------------------------------------------
        // RECEIVE DATA IF MENU WAS OPENED FROM ORDER
        // ------------------------------------------

        receiveIncomingData();

        initializeViews();

        setupCategoryClicks();

        setupSignatureSection();

        setupOrderButton();

        updateOrderCount();
    }

    // =========================================================
    // RECEIVE DATA
    // =========================================================

    private void receiveIncomingData() {

        ArrayList<String> incomingList =
                getIntent().getStringArrayListExtra(
                        "orderList"
                );

        if (incomingList != null) {

            orderList.clear();

            orderList.addAll(
                    incomingList
            );
        }

        // ------------------------------------------
        // PRICE MAP
        // ------------------------------------------

        HashMap<String, Integer>
                incomingPrices =
                (HashMap<String, Integer>)
                        getIntent().getSerializableExtra(
                                "priceMap"
                        );

        if (incomingPrices != null) {

            priceMap.clear();

            priceMap.putAll(
                    incomingPrices
            );
        }

        // ------------------------------------------
        // NAME
        // ------------------------------------------

        String incomingName =
                getIntent().getStringExtra(
                        "name"
                );

        if (incomingName != null) {
            name = incomingName;
        }

        // ------------------------------------------
        // PHONE
        // ------------------------------------------

        String incomingPhone =
                getIntent().getStringExtra(
                        "phone"
                );

        if (incomingPhone != null) {
            phone = incomingPhone;
        }
    }

    // =========================================================
    // INITIALIZE VIEWS
    // =========================================================

    private void initializeViews() {

        btnStarters =
                findViewById(R.id.btnStarters);

        btnSoups =
                findViewById(R.id.btnSoups);

        btnSalads =
                findViewById(R.id.btnSalads);

        btnPasta =
                findViewById(R.id.btnPasta);

        btnChinese =
                findViewById(R.id.btnChinese);

        btnIndian =
                findViewById(R.id.btnIndian);

        btnRice =
                findViewById(R.id.btnRice);

        btnDesserts =
                findViewById(R.id.btnDesserts);

        btnDrinks =
                findViewById(R.id.btnDrinks);

        btnFusion =
                findViewById(R.id.btnFusion);

        btnBreads =
                findViewById(R.id.btnBreads);

        viewAllSignatures =
                findViewById(
                        R.id.viewAllSignatures
                );

        goToOrder =
                findViewById(
                        R.id.goToOrder
                );

        cartIcon =
                findViewById(
                        R.id.cartIcon
                );

        itemsCount =
                findViewById(
                        R.id.itemsCount
                );
    }

    // =========================================================
    // CATEGORY BUTTONS
    // =========================================================

    private void setupCategoryClicks() {

        btnStarters.setOnClickListener(
                v -> openCategory("Starters")
        );

        btnSoups.setOnClickListener(
                v -> openCategory("Soups")
        );

        btnSalads.setOnClickListener(
                v -> openCategory("Salads")
        );

        btnPasta.setOnClickListener(
                v -> openCategory("Pasta")
        );

        btnChinese.setOnClickListener(
                v -> openCategory("Chinese")
        );

        btnIndian.setOnClickListener(
                v -> openCategory("Indian")
        );

        btnRice.setOnClickListener(
                v -> openCategory("Rice")
        );

        btnDesserts.setOnClickListener(
                v -> openCategory("Desserts")
        );

        btnDrinks.setOnClickListener(
                v -> openCategory("Drinks")
        );

        btnFusion.setOnClickListener(
                v -> openCategory("Fusion")
        );

        btnBreads.setOnClickListener(
                v -> openCategory("Breads")
        );
    }

    // =========================================================
    // OPEN CATEGORY
    // =========================================================

    private void openCategory(String category) {

        Intent intent =
                new Intent(
                        MenuActivity.this,
                        SectionActivity.class
                );

        intent.putExtra(
                "section",
                category
        );

        // ------------------------------------------
        // SEND CURRENT ORDER
        // ------------------------------------------

        intent.putStringArrayListExtra(
                "orderList",
                new ArrayList<>(orderList)
        );

        // ------------------------------------------
        // SEND CURRENT PRICES
        // ------------------------------------------

        intent.putExtra(
                "priceMap",
                priceMap
        );

        // ------------------------------------------
        // SEND USER DATA
        // ------------------------------------------

        intent.putExtra(
                "name",
                name
        );

        intent.putExtra(
                "phone",
                phone
        );

        // ------------------------------------------
        // IMPORTANT
        // ------------------------------------------
        // DO NOT USE startActivity()
        //
        // SectionActivity returns the updated cart
        // using setResult().
        // Therefore we MUST use sectionLauncher.
        // ------------------------------------------

        sectionLauncher.launch(intent);
    }

    // =========================================================
    // SIGNATURE MENU
    // =========================================================

    private void setupSignatureSection() {

        viewAllSignatures.setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    MenuActivity.this,
                                    SectionActivity.class
                            );

                    intent.putExtra(
                            "section",
                            "Signature"
                    );

                    intent.putStringArrayListExtra(
                            "orderList",
                            new ArrayList<>(orderList)
                    );

                    intent.putExtra(
                            "priceMap",
                            priceMap
                    );

                    intent.putExtra(
                            "name",
                            name
                    );

                    intent.putExtra(
                            "phone",
                            phone
                    );

                    sectionLauncher.launch(
                            intent
                    );
                }
        );
    }

    // =========================================================
    // VIEW ORDER + CART
    // =========================================================

    private void setupOrderButton() {

        goToOrder.setOnClickListener(
                v -> openOrderPage()
        );

        cartIcon.setOnClickListener(
                v -> openOrderPage()
        );
    }

    // =========================================================
    // OPEN ORDER PAGE
    // =========================================================

    private void openOrderPage() {

        // ------------------------------------------
        // CHECK EMPTY
        // ------------------------------------------

        if (orderList.isEmpty()) {

            android.widget.Toast.makeText(
                    this,
                    "Please add items first",
                    android.widget.Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent =
                new Intent(
                        MenuActivity.this,
                        OrderActivity.class
                );

        // ------------------------------------------
        // SEND ORDER LIST
        // ------------------------------------------

        intent.putStringArrayListExtra(
                "orderList",
                new ArrayList<>(orderList)
        );

        // ------------------------------------------
        // SEND PRICE MAP
        // ------------------------------------------

        intent.putExtra(
                "priceMap",
                priceMap
        );

        // ------------------------------------------
        // SEND CUSTOMER DETAILS
        // ------------------------------------------

        intent.putExtra(
                "name",
                name
        );

        intent.putExtra(
                "phone",
                phone
        );

        orderLauncher.launch(intent);
    }

    // =========================================================
    // UPDATE CART COUNT
    // =========================================================

    private void updateOrderCount() {

        int count =
                orderList.size();

        if (itemsCount != null) {

            if (count == 0) {

                itemsCount.setText(
                        "0 items"
                );

            } else {

                itemsCount.setText(
                        count +
                                (count == 1
                                        ? " item"
                                        : " items")
                );
            }
        }

        // ------------------------------------------
        // VIEW ORDER TEXT
        // ------------------------------------------

        if (goToOrder != null) {

            if (count == 0) {

                goToOrder.setText(
                        "View Order  →"
                );

            } else {

                goToOrder.setText(
                        "View Order  (" +
                                count +
                                ")"
                );
            }
        }

        // ------------------------------------------
        // CART ICON
        // ------------------------------------------

        if (cartIcon != null) {

            if (count == 0) {

                cartIcon.setText(
                        "🛒"
                );

            } else {

                cartIcon.setText(
                        "🛒 " + count
                );
            }
        }
    }
}