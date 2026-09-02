package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView userName;
    private TextView welcomeText;

    // These are LinearLayouts in activity_home.xml
    private LinearLayout dineNowBtn;
    private LinearLayout planVisitBtn;
    private LinearLayout exploreMenuBtn;
    private LinearLayout historyBtn;

    private ImageView profileIcon;

    private String name;
    private String phone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // --------------------------------
        // INITIALIZE VIEWS
        // --------------------------------

        userName = findViewById(R.id.userName);
        welcomeText = findViewById(R.id.welcomeText);

        dineNowBtn = findViewById(R.id.dineNowBtn);
        planVisitBtn = findViewById(R.id.planVisitBtn);
        exploreMenuBtn = findViewById(R.id.exploreMenuBtn);
        historyBtn = findViewById(R.id.historyBtn);

        profileIcon = findViewById(R.id.profileIcon);

        // --------------------------------
        // GET USER DATA
        // --------------------------------

        name = getIntent().getStringExtra("name");
        phone = getIntent().getStringExtra("phone");

        if (name == null || name.trim().isEmpty()) {
            name = "Guest";
        }

        if (phone == null) {
            phone = "";
        }

        // --------------------------------
        // DISPLAY USER NAME
        // --------------------------------

        userName.setText(name);

        welcomeText.setText(
                "Welcome back, " + name + " 👋"
        );

        // --------------------------------
        // DINE NOW
        // --------------------------------

        dineNowBtn.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    TableSelectionActivity.class
            );

            intent.putExtra("name", name);
            intent.putExtra("phone", phone);

            startActivity(intent);
        });

        // --------------------------------
        // PLAN YOUR VISIT
        // --------------------------------

        planVisitBtn.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    FaceScanActivity.class
            );

            intent.putExtra("name", name);
            intent.putExtra("phone", phone);

            startActivity(intent);
        });

        // --------------------------------
        // EXPLORE MENU
        // --------------------------------

        exploreMenuBtn.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    MenuActivity.class
            );

            intent.putExtra("name", name);
            intent.putExtra("phone", phone);

            startActivity(intent);
        });

        // --------------------------------
// ACTIVITY
// --------------------------------

        historyBtn.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    ActivityActivity.class
            );

            intent.putExtra("name", name);
            intent.putExtra("phone", phone);

            startActivity(intent);
        });
        // --------------------------------
        // PROFILE
        // --------------------------------

        profileIcon.setOnClickListener(v -> {

            PopupMenu popup = new PopupMenu(
                    HomeActivity.this,
                    profileIcon
            );

            popup.getMenu().add("My Profile");
            popup.getMenu().add("Dining History");
            popup.getMenu().add("Logout");

            popup.setOnMenuItemClickListener(item -> {

                String selected = item.getTitle().toString();

                // MY PROFILE
                if (selected.equals("My Profile")) {

                    Toast.makeText(
                            HomeActivity.this,
                            name + "\n" + phone,
                            Toast.LENGTH_SHORT
                    ).show();

                }

                // HISTORY
                else if (selected.equals("Dining History")) {

                    Intent intent = new Intent(
                            HomeActivity.this,
                            HistoryActivity.class
                    );

                    intent.putExtra("name", name);
                    intent.putExtra("phone", phone);

                    startActivity(intent);
                }

                // LOGOUT
                else if (selected.equals("Logout")) {

                    Intent intent = new Intent(
                            HomeActivity.this,
                            LoginActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                }

                return true;
            });

            popup.show();
        });
    }
}