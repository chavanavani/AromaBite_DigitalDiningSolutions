package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class OrderActivity extends AppCompatActivity {

    // =========================================================
    // VIEWS
    // =========================================================

    LinearLayout container;

    Button bookBtn;

    TextView emptyText;
    TextView totalItemsText;
    TextView totalAmountText;

    // =========================================================
    // ORDER DATA
    // =========================================================

    HashMap<String, Integer> itemMap = new HashMap<>();

    HashMap<String, Integer> priceMap = new HashMap<>();

    String name = "";
    String phone = "";

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_order);

        // =====================================================
        // TOOLBAR
        // =====================================================

        Toolbar toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {

            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // =====================================================
        // VIEWS
        // =====================================================

        container = findViewById(R.id.container);

        bookBtn = findViewById(R.id.bookBtn);

        emptyText = findViewById(R.id.emptyText);

        totalItemsText = findViewById(R.id.totalItemsText);

        totalAmountText = findViewById(R.id.totalAmountText);

        // =====================================================
        // RECEIVE DATA
        // =====================================================

        receiveData();

        // =====================================================
        // DISPLAY ORDER
        // =====================================================

        rebuildOrderView();

        // =====================================================
        // PLACE ORDER
        // =====================================================

        bookBtn.setOnClickListener(v -> placeOrder());
    }

    // =========================================================
    // RECEIVE DATA
    // =========================================================

    private void receiveData() {

        // -----------------------------------------------------
        // ORDER LIST
        // -----------------------------------------------------

        ArrayList<String> orderList =
                getIntent().getStringArrayListExtra("orderList");

        if (orderList != null) {

            for (String item : orderList) {

                if (item == null || item.trim().isEmpty()) {
                    continue;
                }

                if (itemMap.containsKey(item)) {

                    itemMap.put(
                            item,
                            itemMap.get(item) + 1
                    );

                } else {

                    itemMap.put(
                            item,
                            1
                    );
                }
            }
        }

        // -----------------------------------------------------
        // PRICE MAP
        // -----------------------------------------------------

        Object receivedPriceObject =
                getIntent().getSerializableExtra("priceMap");

        if (receivedPriceObject instanceof HashMap) {

            try {

                HashMap<?, ?> receivedPrices =
                        (HashMap<?, ?>) receivedPriceObject;

                for (Map.Entry<?, ?> entry :
                        receivedPrices.entrySet()) {

                    if (entry.getKey() instanceof String &&
                            entry.getValue() instanceof Integer) {

                        priceMap.put(
                                (String) entry.getKey(),
                                (Integer) entry.getValue()
                        );
                    }
                }

            } catch (Exception ignored) {
            }
        }

        // -----------------------------------------------------
        // USER
        // -----------------------------------------------------

        String receivedName =
                getIntent().getStringExtra("name");

        String receivedPhone =
                getIntent().getStringExtra("phone");

        if (receivedName != null) {
            name = receivedName;
        }

        if (receivedPhone != null) {
            phone = receivedPhone;
        }
    }

    // =========================================================
    // REBUILD ORDER VIEW
    // =========================================================

    private void rebuildOrderView() {

        container.removeAllViews();

        // =====================================================
        // EMPTY
        // =====================================================

        if (itemMap.isEmpty()) {

            if (emptyText != null) {

                emptyText.setVisibility(TextView.VISIBLE);

                emptyText.setText("Your order is empty");
            }

            if (bookBtn != null) {

                bookBtn.setEnabled(false);
                bookBtn.setText("No Items");
            }

            updateTotals();

            return;
        }

        // =====================================================
        // ITEMS AVAILABLE
        // =====================================================

        if (emptyText != null) {
            emptyText.setVisibility(TextView.GONE);
        }

        bookBtn.setEnabled(true);
        bookBtn.setText("Place Order");

        // =====================================================
        // ADD ITEMS
        // =====================================================

        for (String item :
                new ArrayList<>(itemMap.keySet())) {

            addItemView(item);
        }

        updateTotals();
    }

    // =========================================================
    // ITEM VIEW
    // =========================================================

    private void addItemView(String item) {

        LinearLayout row =
                new LinearLayout(this);

        row.setOrientation(
                LinearLayout.HORIZONTAL
        );

        row.setGravity(
                Gravity.CENTER_VERTICAL
        );

        row.setPadding(
                12,
                14,
                12,
                14
        );

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        rowParams.setMargins(
                0,
                6,
                0,
                6
        );

        row.setLayoutParams(rowParams);

        // =====================================================
        // ITEM INFORMATION
        // =====================================================

        LinearLayout info =
                new LinearLayout(this);

        info.setOrientation(
                LinearLayout.VERTICAL
        );

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        info.setLayoutParams(infoParams);

        // =====================================================
        // NAME
        // =====================================================

        TextView nameView =
                new TextView(this);

        nameView.setText(item);

        nameView.setTextSize(16);

        nameView.setTextColor(
                Color.parseColor("#241A16")
        );

        nameView.setTypeface(
                null,
                Typeface.BOLD
        );

        // =====================================================
        // PRICE
        // =====================================================

        int price = getItemPrice(item);

        TextView priceView =
                new TextView(this);

        priceView.setText(
                "₹" + price
        );

        priceView.setTextSize(14);

        priceView.setTextColor(
                Color.DKGRAY
        );

        info.addView(nameView);

        info.addView(priceView);

        // =====================================================
        // MINUS
        // =====================================================

        Button minus =
                new Button(this);

        minus.setText("−");

        minus.setTextSize(20);

        // =====================================================
        // QUANTITY
        // =====================================================

        TextView qty =
                new TextView(this);

        qty.setText(
                String.valueOf(
                        itemMap.get(item)
                )
        );

        qty.setGravity(
                Gravity.CENTER
        );

        qty.setTextSize(16);

        LinearLayout.LayoutParams qtyParams =
                new LinearLayout.LayoutParams(
                        45,
                        50
                );

        qty.setLayoutParams(qtyParams);

        // =====================================================
        // PLUS
        // =====================================================

        Button plus =
                new Button(this);

        plus.setText("+");

        plus.setTextSize(20);

        // =====================================================
        // PLUS CLICK
        // =====================================================

        plus.setOnClickListener(v -> {

            int count =
                    itemMap.get(item) + 1;

            itemMap.put(
                    item,
                    count
            );

            qty.setText(
                    String.valueOf(count)
            );

            updateTotals();
        });

        // =====================================================
        // MINUS CLICK
        // =====================================================

        minus.setOnClickListener(v -> {

            int count =
                    itemMap.get(item) - 1;

            if (count <= 0) {

                itemMap.remove(item);

                rebuildOrderView();

            } else {

                itemMap.put(
                        item,
                        count
                );

                qty.setText(
                        String.valueOf(count)
                );

                updateTotals();
            }
        });

        // =====================================================
        // ADD TO ROW
        // =====================================================

        row.addView(info);

        row.addView(minus);

        row.addView(qty);

        row.addView(plus);

        container.addView(row);
    }

    // =========================================================
    // GET PRICE
    // =========================================================

    private int getItemPrice(String item) {

        if (priceMap.containsKey(item)) {

            Integer price =
                    priceMap.get(item);

            if (price != null) {
                return price;
            }
        }

        // Fallback
        return 150;
    }

    // =========================================================
    // UPDATE TOTALS
    // =========================================================

    private void updateTotals() {

        int totalItems = 0;

        double subtotal = 0;

        for (Map.Entry<String, Integer> entry :
                itemMap.entrySet()) {

            String item =
                    entry.getKey();

            int quantity =
                    entry.getValue();

            int price =
                    getItemPrice(item);

            totalItems += quantity;

            subtotal +=
                    quantity * price;
        }

        // =====================================================
        // TOTAL ITEMS
        // =====================================================

        if (totalItemsText != null) {

            totalItemsText.setText(
                    "Total Items: " +
                            totalItems
            );
        }

        // =====================================================
        // TOTAL AMOUNT
        // =====================================================

        if (totalAmountText != null) {

            totalAmountText.setText(
                    "Subtotal: ₹" +
                            String.format(
                                    "%.2f",
                                    subtotal
                            )
            );
        }
    }

    // =========================================================
    // PLACE ORDER
    // =========================================================

    private void placeOrder() {

        if (itemMap.isEmpty()) {

            Toast.makeText(
                    this,
                    "No items selected",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // =====================================================
        // CONVERT MAP TO LIST
        // =====================================================

        ArrayList<String> finalList =
                new ArrayList<>();

        for (Map.Entry<String, Integer> entry :
                itemMap.entrySet()) {

            String item =
                    entry.getKey();

            int quantity =
                    entry.getValue();

            for (int i = 0;
                 i < quantity;
                 i++) {

                finalList.add(item);
            }
        }

        // =====================================================
        // OPEN BILL
        // =====================================================

        Intent intent =
                new Intent(
                        OrderActivity.this,
                        BillActivity.class
                );

        intent.putStringArrayListExtra(
                "orderList",
                finalList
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

        startActivity(intent);
    }

    // =========================================================
    // BACK
    // =========================================================

    @Override
    public boolean onSupportNavigateUp() {

        finish();

        return true;
    }

    @Override
    public void onBackPressed() {

        finish();
    }
}