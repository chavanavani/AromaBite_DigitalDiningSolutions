package com.example.aromabite;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    DatabaseHelper dbHelper;
    ArrayList<String> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listView);
        dbHelper = new DatabaseHelper(this);
        historyList = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // 🔥 1. LOAD FOOD ORDERS
        Cursor orderCursor = db.rawQuery("SELECT * FROM orders ORDER BY id DESC", null);

        if (orderCursor.moveToFirst()) {

            historyList.add("🍔 FOOD ORDERS\n");

            do {
                String bill = orderCursor.getString(1);
                historyList.add(bill + "\n----------------------\n");
            } while (orderCursor.moveToNext());

        } else {
            historyList.add("🍔 No Food Orders Yet ❌\n");
        }

        orderCursor.close();

        // 🔥 2. LOAD TABLE BOOKINGS
        Cursor bookingCursor = db.rawQuery("SELECT * FROM bookings ORDER BY id DESC", null);

        if (bookingCursor.moveToFirst()) {

            historyList.add("\n📅 TABLE BOOKINGS\n");

            do {
                String name = bookingCursor.getString(1);
                String phone = bookingCursor.getString(2);
                String table = bookingCursor.getString(3);
                String time = bookingCursor.getString(4);
                String amount = bookingCursor.getString(5);

                String booking =
                        "Name: " + name + "\n" +
                                "Phone: " + phone + "\n" +
                                "Table: " + table + "\n" +
                                "Time: " + time + "\n" +
                                "Amount: " + amount;

                historyList.add(booking + "\n----------------------\n");

            } while (bookingCursor.moveToNext());

        } else {
            historyList.add("\n📅 No Table Bookings Yet ❌");
        }

        bookingCursor.close();

        // ✅ SHOW DATA
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        historyList);

        listView.setAdapter(adapter);
    }
}