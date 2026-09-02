package com.example.aromabite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TableConfirmationActivity extends AppCompatActivity {

    TextView tableText;
    TextView userText;

    Button changeTableBtn;
    Button continueMenuBtn;

    String table;
    String name;
    String phone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_table_confirmation);

        tableText = findViewById(R.id.tableText);
        userText = findViewById(R.id.userText);

        changeTableBtn =
                findViewById(R.id.changeTableBtn);

        continueMenuBtn =
                findViewById(R.id.continueMenuBtn);


        table = getIntent().getStringExtra("table");
        name = getIntent().getStringExtra("name");
        phone = getIntent().getStringExtra("phone");


        if (table == null) {
            table = "T01";
        }

        if (name == null) {
            name = "Guest";
        }


        tableText.setText(table);

        userText.setText(
                "Perfect, " + name +
                        ". Your table is ready."
        );


        // CHANGE TABLE

        changeTableBtn.setOnClickListener(v -> {

            finish();
        });


        // CONTINUE TO MENU

        continueMenuBtn.setOnClickListener(v -> {

            Intent intent = new Intent(
                    TableConfirmationActivity.this,
                    MenuActivity.class
            );

            intent.putExtra("name", name);
            intent.putExtra("phone", phone);
            intent.putExtra("table", table);

            startActivity(intent);

            finish();
        });
    }
}