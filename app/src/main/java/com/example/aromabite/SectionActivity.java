package com.example.aromabite;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SectionActivity extends AppCompatActivity {

    // ---------------------------------------------------------
    // CART
    // ---------------------------------------------------------

    private static final Map<String, Integer> cart = new HashMap<>();

    // ---------------------------------------------------------
    // VIEWS
    // ---------------------------------------------------------

    private LinearLayout container;
    private TextView sectionTitle;
    private TextView itemsCount;
    private Button goToOrder;
    private ImageButton backButton;

    private String currentSection = "";

    // ---------------------------------------------------------
    // COLORS
    // ---------------------------------------------------------

    private final int BG_COLOR = Color.rgb(255, 249, 244);
    private final int CARD_COLOR = Color.WHITE;
    private final int PRIMARY_COLOR = Color.rgb(201, 107, 59);
    private final int PRIMARY_DARK = Color.rgb(108, 55, 31);
    private final int TEXT_COLOR = Color.rgb(36, 26, 22);
    private final int SECONDARY_TEXT = Color.rgb(138, 125, 119);
    private final int FILTER_COLOR = Color.rgb(243, 228, 218);

    // ---------------------------------------------------------
    // DISPLAY HELPERS
    // ---------------------------------------------------------

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable roundedBackground(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp((int) radiusDp));
        return drawable;
    }

    private GradientDrawable borderedBackground(int fillColor, int strokeColor, int strokeDp, float radiusDp) {
        GradientDrawable drawable = roundedBackground(fillColor, radiusDp);
        drawable.setStroke(dp(strokeDp), strokeColor);
        return drawable;
    }

    // ---------------------------------------------------------
    // ON CREATE
    // ---------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_section);

        initializeViews();

        currentSection = getIntent().getStringExtra("section");

        if (currentSection == null || currentSection.trim().isEmpty()) {
            currentSection = "Starters";
        }

        setupTopBar();
        createMenu();
        updateCartBar();
    }

    // ---------------------------------------------------------
    // INITIALIZE VIEWS
    // ---------------------------------------------------------

    private void initializeViews() {

        container = findViewById(R.id.container);
        sectionTitle = findViewById(R.id.sectionTitle);
        itemsCount = findViewById(R.id.itemsCount);
        goToOrder = findViewById(R.id.goToOrder);
        backButton = findViewById(R.id.backButton);
    }

    // ---------------------------------------------------------
    // TOP BAR
    // ---------------------------------------------------------

    private void setupTopBar() {

        sectionTitle.setText(currentSection);

        backButton.setOnClickListener(v -> {
            finish();
        });

        goToOrder.setOnClickListener(v -> {
            openOrderPage();
        });
    }

    // ---------------------------------------------------------
// CREATE MENU
// ---------------------------------------------------------

    private void createMenu() {

        if (container == null) {
            return;
        }

        container.removeAllViews();

        // -----------------------------------------------------
        // SIGNATURE COLLECTION
        // -----------------------------------------------------

        if (currentSection.equalsIgnoreCase("Signature")
                || currentSection.equalsIgnoreCase("Popular")
                || currentSection.equalsIgnoreCase("Signature Collection")) {

            createSignatureMenu();
            return;
        }

        // -----------------------------------------------------
        // REGULAR CATEGORIES
        // -----------------------------------------------------

        if (needsVegNonVeg(currentSection)) {

            createCategorySelector();

            // Default = Vegetarian
            createFoodItems(currentSection, "Veg");

        } else {

            createFoodItems(currentSection, "All");
        }
    }

// ---------------------------------------------------------
// WHICH CATEGORIES HAVE VEG / NON-VEG?
// ---------------------------------------------------------

    private boolean needsVegNonVeg(String section) {

        return section.equalsIgnoreCase("Starters")
                || section.equalsIgnoreCase("Soups")
                || section.equalsIgnoreCase("Salads")
                || section.equalsIgnoreCase("Pasta")
                || section.equalsIgnoreCase("Chinese")
                || section.equalsIgnoreCase("Indian")
                || section.equalsIgnoreCase("Rice")
                || section.equalsIgnoreCase("Fusion");
    }

// ---------------------------------------------------------
// VEG / NON VEG SELECTOR
// ---------------------------------------------------------

    private void createCategorySelector() {

        LinearLayout selector = new LinearLayout(this);

        selector.setOrientation(LinearLayout.HORIZONTAL);
        selector.setGravity(Gravity.CENTER);
        selector.setPadding(0, dp(8), 0, dp(18));

        Button vegButton = createFilterButton("Vegetarian");
        Button nonVegButton = createFilterButton("Non-Vegetarian");

        selector.addView(
                vegButton,
                createFilterParams()
        );

        selector.addView(
                nonVegButton,
                createFilterParams()
        );

        container.addView(selector);

        // -----------------------------------------------------
        // VEGETARIAN
        // -----------------------------------------------------

        vegButton.setOnClickListener(v -> {

            setFilterSelected(vegButton, true);
            setFilterSelected(nonVegButton, false);

            removeFoodCardsOnly(selector);

            createFoodItemsAfterSelector(
                    selector,
                    currentSection,
                    "Veg"
            );
        });

        // -----------------------------------------------------
        // NON-VEGETARIAN
        // -----------------------------------------------------

        nonVegButton.setOnClickListener(v -> {

            setFilterSelected(vegButton, false);
            setFilterSelected(nonVegButton, true);

            removeFoodCardsOnly(selector);

            createFoodItemsAfterSelector(
                    selector,
                    currentSection,
                    "NonVeg"
            );
        });

        // Default selection
        setFilterSelected(vegButton, true);
        setFilterSelected(nonVegButton, false);
    }

// ---------------------------------------------------------
// FILTER BUTTON PARAMETERS
// ---------------------------------------------------------

    private LinearLayout.LayoutParams createFilterParams() {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1f
                );

        params.setMargins(
                dp(5),
                0,
                dp(5),
                0
        );

        return params;
    }

// ---------------------------------------------------------
// FILTER BUTTON
// ---------------------------------------------------------

    private Button createFilterButton(String text) {

        Button button = new Button(this);

        button.setText(text);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );
        button.setGravity(Gravity.CENTER);

        button.setMinHeight(0);
        button.setMinWidth(0);

        button.setPadding(
                dp(8),
                0,
                dp(8),
                0
        );

        return button;
    }

// ---------------------------------------------------------
// SELECTED FILTER STYLE
// ---------------------------------------------------------

    private void setFilterSelected(
            Button button,
            boolean selected
    ) {

        if (selected) {

            button.setBackground(
                    roundedBackground(
                            PRIMARY_COLOR,
                            12
                    )
            );

            button.setTextColor(Color.WHITE);

        } else {

            button.setBackground(
                    roundedBackground(
                            FILTER_COLOR,
                            12
                    )
            );

            button.setTextColor(TEXT_COLOR);
        }
    }

// ---------------------------------------------------------
// REMOVE ONLY FOOD CARDS
// ---------------------------------------------------------

    private void removeFoodCardsOnly(View selector) {

        int selectorIndex =
                container.indexOfChild(selector);

        if (selectorIndex == -1) {
            return;
        }

        while (container.getChildCount()
                > selectorIndex + 1) {

            container.removeViewAt(
                    selectorIndex + 1
            );
        }
    }

// ---------------------------------------------------------
// RECREATE ITEMS AFTER FILTER
// ---------------------------------------------------------

    private void createFoodItemsAfterSelector(
            View selector,
            String section,
            String type
    ) {

        createFoodItems(
                section,
                type
        );
    }

// ---------------------------------------------------------
// CREATE FOOD ITEMS
// ---------------------------------------------------------

    private void createFoodItems(
            String section,
            String type
    ) {

        List<FoodItem> items =
                getRegularItems(
                        section,
                        type
                );

        if (items == null) {
            return;
        }

        for (FoodItem item : items) {

            if (item != null) {
                addFoodCard(item);
            }
        }
    }
    // ---------------------------------------------------------
    // SIGNATURE MENU
    // ---------------------------------------------------------

    private void createSignatureMenu() {

        addSignatureHeading(
                "Signature Starters",
                "Chef-crafted starters"
        );

        createSignatureItems(
                "Signature Starters",
                getSignatureStarters()
        );

        addSignatureHeading(
                "Signature Soups",
                "Rich and comforting bowls"
        );

        createSignatureItems(
                "Signature Soups",
                getSignatureSoups()
        );

        addSignatureHeading(
                "Signature Salads",
                "Fresh creations"
        );

        createSignatureItems(
                "Signature Salads",
                getSignatureSalads()
        );

        addSignatureHeading(
                "Signature Pasta",
                "House-special pasta creations"
        );

        createSignatureItems(
                "Signature Pasta",
                getSignaturePasta()
        );

        addSignatureHeading(
                "Signature Chinese",
                "AromaBite Chinese specialties"
        );

        createSignatureItems(
                "Signature Chinese",
                getSignatureChinese()
        );

        addSignatureHeading(
                "Signature Indian",
                "Signature Indian favourites"
        );

        createSignatureItems(
                "Signature Indian",
                getSignatureIndian()
        );

        addSignatureHeading(
                "Signature Rice",
                "Special rice creations"
        );

        createSignatureItems(
                "Signature Rice",
                getSignatureRice()
        );

        addSignatureHeading(
                "Signature Fusion",
                "Creative fusion dishes"
        );

        createSignatureItems(
                "Signature Fusion",
                getSignatureFusion()
        );

        addSignatureHeading(
                "Signature Beverages",
                "House-crafted beverages"
        );

        createSignatureItems(
                "Signature Beverages",
                getSignatureBeverages()
        );

        addSignatureHeading(
                "Signature Desserts",
                "Finish on a sweet note"
        );

        createSignatureItems(
                "Signature Desserts",
                getSignatureDesserts()
        );
    }

    private void createSignatureItems(
            String category,
            List<FoodItem> items
    ) {

        for (FoodItem item : items) {

            addFoodCard(item);
        }
    }

    // ---------------------------------------------------------
    // SIGNATURE HEADING
    // ---------------------------------------------------------

    private void addSignatureHeading(
            String title,
            String subtitle
    ) {
        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.setPadding(dp(8), dp(18), dp(8), dp(8));

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(20);
        titleView.setTextColor(TEXT_COLOR);
        titleView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextSize(12);
        subtitleView.setTextColor(SECONDARY_TEXT);
        subtitleView.setPadding(0, dp(2), 0, 0);

        heading.addView(titleView);
        heading.addView(subtitleView);
        container.addView(heading);
    }

    /// ---------------------------------------------------------
// FOOD CARD
// ---------------------------------------------------------

    private void addFoodCard(FoodItem item) {

        // Card container
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));

        card.setBackground(
                borderedBackground(
                        CARD_COLOR,
                        Color.rgb(238, 229, 222),
                        1,
                        14
                )
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, dp(5), 0, dp(5));

        container.addView(card, cardParams);


        // ---------------------------------------------------------
        // FOOD IMAGE
        // ---------------------------------------------------------

        ImageView image = new ImageView(this);

        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setClipToOutline(true);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        dp(88),
                        dp(88)
                );

        card.addView(image, imageParams);

        // Set food image safely
        setFoodImage(image, item.imageName);


        // ---------------------------------------------------------
        // DETAILS
        // ---------------------------------------------------------

        LinearLayout details = new LinearLayout(this);

        details.setOrientation(LinearLayout.VERTICAL);
        details.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );

        detailsParams.setMargins(
                dp(10),
                0,
                dp(7),
                0
        );

        card.addView(details, detailsParams);


        // ---------------------------------------------------------
        // FOOD NAME
        // ---------------------------------------------------------

        TextView name = new TextView(this);

        name.setText(item.name);
        name.setTextSize(17);
        name.setTextColor(TEXT_COLOR);
        name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        name.setMaxLines(2);
        name.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        details.addView(
                name,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );


        // ---------------------------------------------------------
        // DESCRIPTION
        // ---------------------------------------------------------

        TextView description = new TextView(this);

        description.setText(item.description);
        description.setTextSize(12);
        description.setTextColor(SECONDARY_TEXT);
        description.setMaxLines(2);
        description.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        LinearLayout.LayoutParams descParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        descParams.setMargins(
                0,
                dp(2),
                0,
                dp(2)
        );

        details.addView(description, descParams);


        // ---------------------------------------------------------
        // PRICE
        // ---------------------------------------------------------

        TextView price = new TextView(this);

        price.setText("₹" + item.price);
        price.setTextSize(16);
        price.setTextColor(TEXT_COLOR);
        price.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        details.addView(price);


        // ---------------------------------------------------------
        // QUANTITY CONTROLS
        // ---------------------------------------------------------

        LinearLayout quantityLayout = new LinearLayout(this);

        quantityLayout.setOrientation(
                LinearLayout.HORIZONTAL
        );

        quantityLayout.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams quantityParams =
                new LinearLayout.LayoutParams(
                        dp(84),
                        dp(42)
                );

        card.addView(
                quantityLayout,
                quantityParams
        );


        Button minus =
                createQuantityButton("−");

        TextView quantity =
                createQuantityText();

        Button plus =
                createQuantityButton("+");


        quantityLayout.addView(
                minus,
                new LinearLayout.LayoutParams(
                        dp(28),
                        dp(40)
                )
        );

        quantityLayout.addView(
                quantity,
                new LinearLayout.LayoutParams(
                        dp(28),
                        dp(40)
                )
        );

        quantityLayout.addView(
                plus,
                new LinearLayout.LayoutParams(
                        dp(28),
                        dp(40)
                )
        );


        // ---------------------------------------------------------
        // CURRENT QUANTITY
        // ---------------------------------------------------------

        int currentQuantity =
                getQuantity(item.id);

        quantity.setText(
                String.valueOf(currentQuantity)
        );


        // ---------------------------------------------------------
        // PLUS
        // ---------------------------------------------------------

        plus.setOnClickListener(v -> {

            int count =
                    getQuantity(item.id) + 1;

            cart.put(
                    item.id,
                    count
            );

            quantity.setText(
                    String.valueOf(count)
            );

            updateCartBar();
        });


        // ---------------------------------------------------------
        // MINUS
        // ---------------------------------------------------------

        minus.setOnClickListener(v -> {

            int count =
                    getQuantity(item.id);

            if (count > 0) {

                count--;

                if (count == 0) {

                    cart.remove(item.id);

                } else {

                    cart.put(
                            item.id,
                            count
                    );
                }

                quantity.setText(
                        String.valueOf(count)
                );

                updateCartBar();
            }
        });
    }


// ---------------------------------------------------------
// SET FOOD IMAGE
// ---------------------------------------------------------

    private void setFoodImage(
            ImageView imageView,
            String imageName
    ) {

        // Default image
        imageView.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        if (imageName == null ||
                imageName.trim().isEmpty()) {

            return;
        }

        String cleanName =
                imageName.trim();

        // Remove file extension if present
        if (cleanName.toLowerCase().endsWith(".jpg")) {

            cleanName =
                    cleanName.substring(
                            0,
                            cleanName.length() - 4
                    );

        } else if (
                cleanName.toLowerCase().endsWith(".jpeg")
        ) {

            cleanName =
                    cleanName.substring(
                            0,
                            cleanName.length() - 5
                    );

        } else if (
                cleanName.toLowerCase().endsWith(".png")
        ) {

            cleanName =
                    cleanName.substring(
                            0,
                            cleanName.length() - 4
                    );
        }


        // Convert possible spaces/dashes to drawable-safe name
        cleanName =
                cleanName.toLowerCase()
                        .replace(" ", "_")
                        .replace("-", "_");


        int resourceId =
                getResources().getIdentifier(
                        cleanName,
                        "drawable",
                        getPackageName()
                );


        if (resourceId != 0) {

            imageView.setImageResource(
                    resourceId
            );
        }
    }


// ---------------------------------------------------------
// QUANTITY BUTTON
// ---------------------------------------------------------

    private Button createQuantityButton(
            String text
    ) {

        Button button =
                new Button(this);

        button.setText(text);
        button.setTextSize(18);
        button.setTextColor(PRIMARY_DARK);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);

        button.setMinHeight(0);
        button.setMinWidth(0);

        button.setPadding(
                0,
                0,
                0,
                0
        );

        button.setBackground(
                roundedBackground(
                        FILTER_COLOR,
                        9
                )
        );

        return button;
    }


// ---------------------------------------------------------
// QUANTITY TEXT
// ---------------------------------------------------------

    private TextView createQuantityText() {

        TextView textView =
                new TextView(this);

        textView.setTextSize(14);
        textView.setTextColor(TEXT_COLOR);

        textView.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        textView.setGravity(
                Gravity.CENTER
        );

        textView.setPadding(
                0,
                0,
                0,
                0
        );

        return textView;
    }
// ---------------------------------------------------------
// CART QUANTITY
// ---------------------------------------------------------

    private int getQuantity(String id) {

        if (cart.containsKey(id)) {

            return cart.get(id);
        }

        return 0;
    }

// ---------------------------------------------------------
// UPDATE CART BAR
// ---------------------------------------------------------

    private void updateCartBar() {

        int totalItems = 0;

        for (Integer quantity : cart.values()) {

            totalItems += quantity;
        }

        if (itemsCount != null) {

            itemsCount.setText(
                    totalItems + (totalItems == 1 ? " item" : " items")
            );
        }
    }

// ---------------------------------------------------------
// OPEN ORDER
// ---------------------------------------------------------

    private void openOrderPage() {

        Intent intent = new Intent(
                SectionActivity.this,
                OrderActivity.class
        );

        ArrayList<String> orderList = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {

            String itemId = entry.getKey();
            int quantity = entry.getValue();

            for (int i = 0; i < quantity; i++) {
                orderList.add(itemId);
            }
        }

        intent.putStringArrayListExtra("orderList", orderList);

        startActivity(intent);
    }

    // =========================================================
    // REGULAR MENU DATA
    // =========================================================

    private List<FoodItem> getRegularItems(
            String section,
            String type
    ) {

        List<FoodItem> list = new ArrayList<>();

        // -----------------------------------------------------
        // STARTERS
        // -----------------------------------------------------

        if (section.equalsIgnoreCase("Starters")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_starter_1",
                        "Paneer Tikka",
                        "Tender paneer with aromatic spices",
                        249,
                        "vegstarter1"
                ));

                list.add(new FoodItem(
                        "veg_starter_2",
                        "Crispy Corn",
                        "Golden crispy corn with herbs",
                        219,
                        "vegstarter2"
                ));

                list.add(new FoodItem(
                        "veg_starter_3",
                        "Veg Seekh Kebab",
                        "Spiced vegetable kebabs",
                        239,
                        "vegstarter3"
                ));

                list.add(new FoodItem(
                        "veg_starter_4",
                        "Tandoori Mushroom",
                        "Char-grilled mushrooms with spices",
                        259,
                        "vegstarter4"
                ));

                list.add(new FoodItem(
                        "veg_starter_5",
                        "Hara Bhara Kebab",
                        "Green vegetable and spinach kebabs",
                        229,
                        "vegstarter5"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_starter_1",
                        "Chicken Tikka",
                        "Classic tandoori chicken pieces",
                        299,
                        "nonvegstarter1"
                ));

                list.add(new FoodItem(
                        "nonveg_starter_2",
                        "Chicken Seekh Kebab",
                        "Minced chicken with aromatic spices",
                        319,
                        "nonvegstarter2"
                ));

                list.add(new FoodItem(
                        "nonveg_starter_3",
                        "Chicken 65",
                        "Crispy spicy fried chicken",
                        289,
                        "nonvegstarter3"
                ));

                list.add(new FoodItem(
                        "nonveg_starter_4",
                        "Tandoori Chicken Wings",
                        "Smoky marinated chicken wings",
                        309,
                        "nonvegstarter4"
                ));

                list.add(new FoodItem(
                        "nonveg_starter_5",
                        "Chicken Malai Tikka",
                        "Creamy and tender chicken tikka",
                        329,
                        "nonvegstarter5"
                ));
            }
        }

        // -----------------------------------------------------
        // SOUPS
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Soups")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_soup_1",
                        "Creamy Tomato Soup",
                        "Slow-cooked tomato soup with herbs",
                        179,
                        "vegsoup1"
                ));

                list.add(new FoodItem(
                        "veg_soup_2",
                        "Hot & Sour Vegetable Soup",
                        "Spicy and tangy vegetable broth",
                        189,
                        "vegsoup2"
                ));

                list.add(new FoodItem(
                        "veg_soup_3",
                        "Sweet Corn Soup",
                        "Comforting sweet corn and vegetable soup",
                        179,
                        "vegsoup3"
                ));

                list.add(new FoodItem(
                        "veg_soup_4",
                        "Manchow Vegetable Soup",
                        "Spicy Indo-Chinese vegetable soup",
                        199,
                        "vegsoup4"
                ));
                list.add(new FoodItem(
                        "veg_soup_5",
                        "Manchow Vegetable Soup",
                        "Spicy Indo-Chinese vegetable soup",
                        199,
                        "vegsoup5"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_soup_1",
                        "Chicken Manchow Soup",
                        "Spicy chicken and vegetable broth",
                        219,
                        "nonvegsoup1"
                ));

                list.add(new FoodItem(
                        "nonveg_soup_2",
                        "Chicken Hot & Sour Soup",
                        "Tangy broth with tender chicken",
                        219,
                        "nonvegsoup2"
                ));

                list.add(new FoodItem(
                        "nonveg_soup_3",
                        "Chicken Sweet Corn Soup",
                        "Creamy corn soup with chicken",
                        209,
                        "nonvegsoup3"
                ));

                list.add(new FoodItem(
                        "nonveg_soup_4",
                        "Chicken Clear Soup",
                        "Light aromatic chicken broth",
                        199,
                        "nonvegsoup4"
                ));
            }
        }

        // -----------------------------------------------------
        // SALADS
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Salads")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_salad_1",
                        "Garden Fresh Salad",
                        "Fresh seasonal vegetables and herbs",
                        199,
                        "vegsalad1"
                ));

                list.add(new FoodItem(
                        "veg_salad_2",
                        "Paneer Tikka Salad",
                        "Fresh greens with grilled paneer",
                        249,
                        "vegsalad2"
                ));

                list.add(new FoodItem(
                        "veg_salad_3",
                        "Mediterranean Salad",
                        "Fresh vegetables with Mediterranean flavours",
                        229,
                        "vegsalad3"
                ));

                list.add(new FoodItem(
                        "veg_salad_4",
                        "Corn & Bean Salad",
                        "Sweet corn, beans and fresh vegetables",
                        219,
                        "vegsalad4"
                ));
                list.add(new FoodItem(
                        "veg_salad_5",
                        "Corn & Bean Salad",
                        "Sweet corn, beans and fresh vegetables",
                        219,
                        "vegsalad5"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_salad_1",
                        "Grilled Chicken Salad",
                        "Grilled chicken with fresh greens",
                        279,
                        "nonvegsalad1"
                ));

                list.add(new FoodItem(
                        "nonveg_salad_2",
                        "Chicken Caesar Salad",
                        "Chicken, lettuce and creamy dressing",
                        289,
                        "nonvegsalad2"
                ));

                list.add(new FoodItem(
                        "nonveg_salad_3",
                        "Spicy Chicken Salad",
                        "Fresh greens with spicy chicken",
                        279,
                        "nonvegsalad3"
                ));

                list.add(new FoodItem(
                        "nonveg_salad_4",
                        "Smoked Chicken Salad",
                        "Smoked chicken with crisp vegetables",
                        299,
                        "nonvegsalad4"
                ));
            }
        }

        // -----------------------------------------------------
        // PASTA
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Pasta")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_pasta_1",
                        "White Sauce Pasta",
                        "Creamy pasta with herbs and vegetables",
                        279,
                        "vegpasta1"
                ));

                list.add(new FoodItem(
                        "veg_pasta_2",
                        "Red Sauce Pasta",
                        "Classic tomato-based pasta",
                        259,
                        "vegpasta2"
                ));

                list.add(new FoodItem(
                        "veg_pasta_3",
                        "Pesto Pasta",
                        "Basil pesto pasta with fresh herbs",
                        299,
                        "vegpasta3"
                ));

                list.add(new FoodItem(
                        "veg_pasta_4",
                        "Creamy Alfredo Pasta",
                        "Rich creamy Alfredo sauce",
                        319,
                        "vegpasta4"
                ));

                list.add(new FoodItem(
                        "veg_pasta_5",
                        "Arrabbiata Pasta",
                        "Spicy tomato and herb pasta",
                        289,
                        "vegpasta5"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_pasta_1",
                        "Chicken Alfredo Pasta",
                        "Creamy Alfredo pasta with grilled chicken",
                        349,
                        "nonvegpasta1"
                ));

                list.add(new FoodItem(
                        "nonveg_pasta_2",
                        "Chicken Arrabbiata Pasta",
                        "Spicy tomato pasta with chicken",
                        329,
                        "nonvegpasta2"
                ));

                list.add(new FoodItem(
                        "nonveg_pasta_3",
                        "Chicken Pesto Pasta",
                        "Basil pesto pasta with chicken",
                        359,
                        "nonvegpasta3"
                ));

                list.add(new FoodItem(
                        "nonveg_pasta_4",
                        "Creamy Chicken Pasta",
                        "Creamy pasta with tender chicken",
                        349,
                        "nonvegpasta4"
                ));

                list.add(new FoodItem(
                        "nonveg_pasta_5",
                        "Spicy Chicken Pasta",
                        "Spicy pasta with grilled chicken",
                        339,
                        "nonvegpasta5"
                ));
            }
        }

        // -----------------------------------------------------
        // CHINESE
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Chinese")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_chinese_1",
                        "Veg Hakka Noodles",
                        "Wok-tossed noodles with vegetables",
                        229,
                        "vegchinese1"
                ));

                list.add(new FoodItem(
                        "veg_chinese_2",
                        "Veg Manchurian",
                        "Crispy vegetable balls in Manchurian sauce",
                        239,
                        "vegchinese2"
                ));

                list.add(new FoodItem(
                        "veg_chinese_3",
                        "Chilli Paneer",
                        "Paneer tossed in spicy Chinese sauce",
                        269,
                        "vegchinese3"
                ));

                list.add(new FoodItem(
                        "veg_chinese_4",
                        "Schezwan Fried Rice",
                        "Spicy wok-fried rice",
                        239,
                        "vegchinese4"
                ));

                list.add(new FoodItem(
                        "veg_chinese_5",
                        "Crispy Chilli Potato",
                        "Crispy potatoes in chilli sauce",
                        219,
                        "vegchinese5"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_chinese_1",
                        "Chicken Hakka Noodles",
                        "Wok-tossed noodles with chicken",
                        289,
                        "nonvegchinese1"
                ));

                list.add(new FoodItem(
                        "nonveg_chinese_2",
                        "Chicken Manchurian",
                        "Chicken tossed in Manchurian sauce",
                        299,
                        "nonvegchinese2"
                ));

                list.add(new FoodItem(
                        "nonveg_chinese_3",
                        "Chilli Chicken",
                        "Tender chicken in spicy chilli sauce",
                        309,
                        "nonvegchinese3"
                ));

                list.add(new FoodItem(
                        "nonveg_chinese_4",
                        "Chicken Schezwan Rice",
                        "Spicy fried rice with chicken",
                        299,
                        "nonvegchinese4"
                ));

                list.add(new FoodItem(
                        "nonveg_chinese_5",
                        "Dragon Chicken",
                        "Crispy chicken in a fiery sauce",
                        329,
                        "nonvegchinese5"
                ));
            }
        }

        // -----------------------------------------------------
        // INDIAN
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Indian")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_indian_1",
                        "Paneer Butter Masala",
                        "Paneer in rich tomato butter gravy",
                        289,
                        "vegindian1"
                ));

                list.add(new FoodItem(
                        "veg_indian_2",
                        "Kadai Paneer",
                        "Paneer with peppers and aromatic spices",
                        279,
                        "vegindian2"
                ));

                list.add(new FoodItem(
                        "veg_indian_3",
                        "Dal Makhani",
                        "Slow-cooked creamy black lentils",
                        249,
                        "vegindian3"
                ));

                list.add(new FoodItem(
                        "veg_indian_4",
                        "Veg Kolhapuri",
                        "Mixed vegetables in spicy gravy",
                        259,
                        "vegindian4"
                ));

                list.add(new FoodItem(
                        "veg_indian_5",
                        "Palak Paneer",
                        "Paneer in creamy spinach gravy",
                        279,
                        "vegindian5"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_indian_1",
                        "Butter Chicken",
                        "Tender chicken in buttery tomato gravy",
                        329,
                        "nonvegindian1"
                ));

                list.add(new FoodItem(
                        "nonveg_indian_2",
                        "Chicken Tikka Masala",
                        "Grilled chicken in spiced tomato gravy",
                        339,
                        "nonvegindian2"
                ));

                list.add(new FoodItem(
                        "nonveg_indian_3",
                        "Kadai Chicken",
                        "Chicken with peppers and aromatic spices",
                        329,
                        "nonvegindian3"
                ));

                list.add(new FoodItem(
                        "nonveg_indian_4",
                        "Chicken Handi",
                        "Creamy slow-cooked chicken curry",
                        349,
                        "nonvegindian4"
                ));

                list.add(new FoodItem(
                        "nonveg_indian_5",
                        "Chicken Tandoori",
                        "Classic roasted tandoori chicken",
                        359,
                        "nonvegindian5"
                ));
            }
        }

        // -----------------------------------------------------
        // RICE
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Rice")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_rice_1",
                        "Veg Fried Rice",
                        "Wok-fried rice with fresh vegetables",
                        219,
                        "vegrice1"
                ));

                list.add(new FoodItem(
                        "veg_rice_2",
                        "Veg Biryani",
                        "Aromatic basmati rice with vegetables",
                        249,
                        "vegrice2"
                ));

                list.add(new FoodItem(
                        "veg_rice_3",
                        "Paneer Biryani",
                        "Basmati rice with spiced paneer",
                        279,
                        "vegrice3"
                ));

                list.add(new FoodItem(
                        "veg_rice_4",
                        "Schezwan Veg Rice",
                        "Spicy Schezwan-style fried rice",
                        239,
                        "vegrice4"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_rice_1",
                        "Chicken Biryani",
                        "Aromatic basmati rice with chicken",
                        329,
                        "nonvegrice1"
                ));

                list.add(new FoodItem(
                        "nonveg_rice_2",
                        "Chicken Fried Rice",
                        "Wok-fried rice with tender chicken",
                        289,
                        "nonvegrice2"
                ));

                list.add(new FoodItem(
                        "nonveg_rice_3",
                        "Chicken Schezwan Rice",
                        "Spicy fried rice with chicken",
                        299,
                        "nonvegrice3"
                ));

                list.add(new FoodItem(
                        "nonveg_rice_4",
                        "Mutton Biryani",
                        "Fragrant rice with tender mutton",
                        379,
                        "nonvegrice4"
                ));
            }
        }

        // -----------------------------------------------------
        // FUSION
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Fusion")) {

            if (type.equals("Veg")) {

                list.add(new FoodItem(
                        "veg_fusion_1",
                        "Paneer Tikka Pizza",
                        "Indian paneer tikka meets Italian pizza",
                        329,
                        "vegfusion1"
                ));

                list.add(new FoodItem(
                        "veg_fusion_2",
                        "Masala Pasta",
                        "Pasta with Indian spices",
                        289,
                        "vegfusion2"
                ));

                list.add(new FoodItem(
                        "veg_fusion_3",
                        "Tandoori Paneer Wrap",
                        "Tandoori paneer in a fresh wrap",
                        259,
                        "vegfusion3"
                ));

                list.add(new FoodItem(
                        "veg_fusion_4",
                        "Schezwan Paneer Bowl",
                        "Paneer with rice and Schezwan flavours",
                        299,
                        "vegfusion4"
                ));

                list.add(new FoodItem(
                        "veg_fusion_5",
                        "Indian Style Alfredo",
                        "Creamy Alfredo with Indian spices",
                        319,
                        "vegfusion5"
                ));

            } else {

                list.add(new FoodItem(
                        "nonveg_fusion_1",
                        "Tandoori Chicken Pizza",
                        "Tandoori chicken with cheesy pizza",
                        369,
                        "nonvegfusion1"
                ));

                list.add(new FoodItem(
                        "nonveg_fusion_2",
                        "Chicken Tikka Pasta",
                        "Creamy pasta with chicken tikka",
                        349,
                        "nonvegfusion2"
                ));

                list.add(new FoodItem(
                        "nonveg_fusion_3",
                        "Schezwan Chicken Wrap",
                        "Spicy chicken with Schezwan flavours",
                        289,
                        "nonvegfusion3"
                ));

                list.add(new FoodItem(
                        "nonveg_fusion_4",
                        "Butter Chicken Pasta",
                        "Indian butter chicken with pasta",
                        369,
                        "nonvegfusion4"
                ));

                list.add(new FoodItem(
                        "nonveg_fusion_5",
                        "Chicken Tikka Mac & Cheese",
                        "Creamy mac and cheese with chicken tikka",
                        379,
                        "nonvegfusion5"
                ));
            }
        }

        // -----------------------------------------------------
        // DESSERTS
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Desserts")) {

            list.add(new FoodItem(
                    "dessert_1",
                    "Chocolate Brownie",
                    "Warm chocolate brownie",
                    179,
                    "cakedessart1"
            ));

            list.add(new FoodItem(
                    "dessert_2",
                    "Chocolate Lava Cake",
                    "Warm cake with molten chocolate",
                    199,
                    "cakedessart2"
            ));

            list.add(new FoodItem(
                    "dessert_3",
                    "Classic Cheesecake",
                    "Creamy baked cheesecake",
                    219,
                    "cakedessart3"
            ));

            list.add(new FoodItem(
                    "dessert_4",
                    "Ice Cream Sundae",
                    "Creamy ice cream with toppings",
                    189,
                    "cakedessart4"
            ));

            list.add(new FoodItem(
                    "dessert_5",
                    "Indian Dessert Platter",
                    "Selection of Indian sweet favourites",
                    249,
                    "cakedessart5"
            ));
        }

        // -----------------------------------------------------
        // DRINKS
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Drinks")
                || section.equalsIgnoreCase("Beverages")) {

            list.add(new FoodItem(
                    "drink_1",
                    "Fresh Lime Cooler",
                    "Refreshing lime and mint cooler",
                    129,
                    "mbeverages1"
            ));

            list.add(new FoodItem(
                    "drink_2",
                    "Mango Smoothie",
                    "Creamy fresh mango smoothie",
                    169,
                    "mbeverages2"
            ));

            list.add(new FoodItem(
                    "drink_3",
                    "Strawberry Shake",
                    "Fresh strawberry milkshake",
                    179,
                    "mbeverages3"
            ));

            list.add(new FoodItem(
                    "drink_4",
                    "Cold Coffee",
                    "Chilled creamy coffee",
                    159,
                    "mbeverages4"
            ));
        }

        // -----------------------------------------------------
        // BREADS
        // -----------------------------------------------------

        else if (section.equalsIgnoreCase("Breads")) {

            list.add(new FoodItem(
                    "bread_1",
                    "Butter Naan",
                    "Soft naan finished with butter",
                    69,
                    "froti1"
            ));

            list.add(new FoodItem(
                    "bread_2",
                    "Garlic Naan",
                    "Naan topped with garlic and herbs",
                    89,
                    "froti2"
            ));

            list.add(new FoodItem(
                    "bread_3",
                    "Cheese Naan",
                    "Soft naan filled with cheese",
                    119,
                    "froti3"
            ));

            list.add(new FoodItem(
                    "bread_4",
                    "Tandoori Roti",
                    "Traditional clay-oven roasted roti",
                    49,
                    "froti4"
            ));
        }

        return list;
    }

    // =========================================================
    // SIGNATURE DATA
    // =========================================================

    private List<FoodItem> getSignatureStarters() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_starter_1",
                "AromaBite Royal Platter",
                "Chef's selection of signature starters",
                399,
                "startersignature1"
        ));

        list.add(new FoodItem(
                "signature_starter_2",
                "Smoky Paneer Skewers",
                "Char-grilled paneer with signature spices",
                329,
                "startersignature2"
        ));

        list.add(new FoodItem(
                "signature_starter_3",
                "Crispy Lotus Delight",
                "Crispy lotus stem with house seasoning",
                299,
                "startersignature3"
        ));

        list.add(new FoodItem(
                "signature_starter_4",
                "Tandoori Signature Bites",
                "Chef-special tandoori bites",
                349,
                "startersignature4"
        ));

        list.add(new FoodItem(
                "signature_starter_5",
                "AromaBite Kebab Platter",
                "Selection of house kebabs",
                429,
                "startersignature5"
        ));

        return list;
    }

    private List<FoodItem> getSignatureSoups() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_soup_1",
                "Roasted Tomato Bisque",
                "Slow-roasted tomato soup with herbs",
                249,
                "soupsignature1"
        ));

        list.add(new FoodItem(
                "signature_soup_2",
                "Creamy Mushroom Velouté",
                "Rich mushroom soup with cream",
                259,
                "soupsignature2"
        ));

        list.add(new FoodItem(
                "signature_soup_3",
                "Thai Coconut Soup",
                "Aromatic coconut broth with Thai flavours",
                269,
                "soupsignature3"
        ));

        list.add(new FoodItem(
                "signature_soup_4",
                "AromaBite Signature Soup",
                "Chef's special house soup",
                279,
                "soupsignature4"
        ));

        return list;
    }

    private List<FoodItem> getSignatureSalads() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_salad_1",
                "AromaBite Garden Bowl",
                "Fresh seasonal vegetables and house dressing",
                269,
                "saladsignature1"
        ));

        list.add(new FoodItem(
                "signature_salad_2",
                "Paneer Harvest Salad",
                "Grilled paneer with fresh greens",
                289,
                "saladsignature2"
        ));

        list.add(new FoodItem(
                "signature_salad_3",
                "Mediterranean Signature Salad",
                "Fresh Mediterranean-inspired creation",
                299,
                "saladsignature3"
        ));

        list.add(new FoodItem(
                "signature_salad_4",
                "Chef's Green Salad",
                "Signature greens and house dressing",
                279,
                "saladsignature4"
        ));

        return list;
    }

    private List<FoodItem> getSignaturePasta() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_pasta_1",
                "Truffle Cream Pasta",
                "Creamy pasta with aromatic truffle flavours",
                349,
                "pastasignature1"
        ));

        list.add(new FoodItem(
                "signature_pasta_2",
                "Roasted Garlic Alfredo",
                "Creamy Alfredo with roasted garlic",
                339,
                "pastasignature2"
        ));

        list.add(new FoodItem(
                "signature_pasta_3",
                "Pesto Burrata Pasta",
                "Basil pesto pasta with creamy burrata",
                379,
                "pastasignature3"
        ));

        list.add(new FoodItem(
                "signature_pasta_4",
                "Spicy Signature Arrabbiata",
                "House-style spicy tomato pasta",
                329,
                "pastasignature4"
        ));

        return list;
    }

    private List<FoodItem> getSignatureChinese() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_chinese_1",
                "Dragon Paneer",
                "Crispy paneer with signature spicy sauce",
                329,
                "chinesesignature1"
        ));

        list.add(new FoodItem(
                "signature_chinese_2",
                "AromaBite Wok Noodles",
                "Chef-special wok-tossed noodles",
                319,
                "chinesesignature2"
        ));

        list.add(new FoodItem(
                "signature_chinese_3",
                "Schezwan Treasure Bowl",
                "Signature spicy Chinese bowl",
                339,
                "chinesesignature3"
        ));

        list.add(new FoodItem(
                "signature_chinese_4",
                "Crispy Asian Delight",
                "Crispy bites with Asian-inspired sauce",
                349,
                "chinesesignature4"
        ));

        list.add(new FoodItem(
                "signature_chinese_5",
                "AromaBite Wok Special",
                "Chef's signature Chinese creation",
                359,
                "chinesesignature5"
        ));

        return list;
    }

    private List<FoodItem> getSignatureIndian() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_indian_1",
                "Royal Paneer Signature",
                "Paneer in a rich house gravy",
                349,
                "indiansignature1"
        ));

        list.add(new FoodItem(
                "signature_indian_2",
                "AromaBite Dal Royale",
                "Slow-cooked dal with signature tempering",
                299,
                "indiansignature2"
        ));

        list.add(new FoodItem(
                "signature_indian_3",
                "Royal Tandoori Platter",
                "Chef-selected tandoori specialties",
                429,
                "indiansignature3"
        ));

        list.add(new FoodItem(
                "signature_indian_4",
                "Signature Handi",
                "Rich slow-cooked Indian curry",
                379,
                "indiansignature4"
        ));

        list.add(new FoodItem(
                "signature_indian_5",
                "AromaBite Royal Curry",
                "House-special Indian curry",
                389,
                "indiansignature5"
        ));

        return list;
    }

    private List<FoodItem> getSignatureRice() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_rice_1",
                "AromaBite Royal Biryani",
                "Fragrant basmati rice with signature spices",
                369,
                "ricesignature1"
        ));

        list.add(new FoodItem(
                "signature_rice_2",
                "Saffron Vegetable Rice",
                "Aromatic rice infused with saffron",
                319,
                "ricesignature2"
        ));

        list.add(new FoodItem(
                "signature_rice_3",
                "Chef's Special Rice Bowl",
                "Signature rice creation",
                339,
                "ricesignature3"
        ));

        list.add(new FoodItem(
                "signature_rice_4",
                "Royal Dum Rice",
                "Slow-cooked aromatic rice",
                349,
                "ricesignature4"
        ));

        return list;
    }

    private List<FoodItem> getSignatureFusion() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_fusion_1",
                "AromaBite Fusion Bowl",
                "Creative blend of global flavours",
                399,
                "fusionsignature1"
        ));

        list.add(new FoodItem(
                "signature_fusion_2",
                "Tandoori Pasta Fusion",
                "Italian pasta with Indian flavours",
                369,
                "fusionsignature2"
        ));

        list.add(new FoodItem(
                "signature_fusion_3",
                "Asian Spice Fusion",
                "Modern fusion with Asian flavours",
                379,
                "fusionsignature3"
        ));

        list.add(new FoodItem(
                "signature_fusion_4",
                "Royal Fusion Platter",
                "Chef's selection of fusion creations",
                449,
                "fusionsignature4"
        ));

        list.add(new FoodItem(
                "signature_fusion_5",
                "AromaBite Signature Fusion",
                "Our chef's special fusion creation",
                399,
                "fusionsignature5"
        ));

        return list;
    }

    private List<FoodItem> getSignatureBeverages() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_beverage_1",
                "AromaBite Sunset",
                "Refreshing house-crafted cooler",
                199,
                "beveragessignature1"
        ));

        list.add(new FoodItem(
                "signature_beverage_2",
                "Berry Garden Fizz",
                "Fruity sparkling signature drink",
                219,
                "beveragessignature2"
        ));

        list.add(new FoodItem(
                "signature_beverage_3",
                "Mango Mint Cooler",
                "Mango and fresh mint cooler",
                209,
                "beveragessignature3"
        ));

        list.add(new FoodItem(
                "signature_beverage_4",
                "Royal Cold Coffee",
                "Rich signature cold coffee",
                229,
                "beveragessignature4"
        ));

        return list;
    }

    private List<FoodItem> getSignatureDesserts() {

        List<FoodItem> list = new ArrayList<>();

        list.add(new FoodItem(
                "signature_dessert_1",
                "AromaBite Chocolate Dream",
                "Rich signature chocolate dessert",
                249,
                "dessartsignature1"
        ));

        list.add(new FoodItem(
                "signature_dessert_2",
                "Royal Cheesecake",
                "Creamy house-style cheesecake",
                269,
                "dessartsignature2"
        ));

        list.add(new FoodItem(
                "signature_dessert_3",
                "Warm Lava Delight",
                "Warm chocolate dessert with molten centre",
                279,
                "dessartsignature3"
        ));

        list.add(new FoodItem(
                "signature_dessert_4",
                "AromaBite Dessert Platter",
                "Chef's selection of sweet creations",
                329,
                "dessartsignature4"
        ));

        return list;
    }

    // =========================================================
    // FOOD ITEM CLASS
    // =========================================================

    private static class FoodItem {

        String id;
        String name;
        String description;
        int price;
        String imageName;

        FoodItem(
                String id,
                String name,
                String description,
                int price,
                String imageName
        ) {

            this.id = id;
            this.name = name;
            this.description = description;
            this.price = price;
            this.imageName = imageName;
        }
    }
}