package com.example.aromabite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "AromaBiteDB";
    private static final int DATABASE_VERSION = 3; // 🔥 UPDATED AGAIN

    private static final String TABLE_USERS = "users";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_BOOKINGS = "bookings"; // ✅ NEW

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 👤 USERS
        String CREATE_USERS = "CREATE TABLE " + TABLE_USERS +
                "(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, phone TEXT)";
        db.execSQL(CREATE_USERS);

        // 🍔 FOOD ORDERS
        String CREATE_ORDERS = "CREATE TABLE " + TABLE_ORDERS +
                "(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "details TEXT)";
        db.execSQL(CREATE_ORDERS);

        // 📅 TABLE BOOKINGS (🔥 NEW)
        String CREATE_BOOKINGS = "CREATE TABLE " + TABLE_BOOKINGS +
                "(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "phone TEXT, " +
                "table_no TEXT, " +
                "time TEXT, " +
                "amount TEXT)";
        db.execSQL(CREATE_BOOKINGS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);

        onCreate(db);
    }

    // 🔹 INSERT USER
    public void insertUser(String name, String phone) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);

        db.insert(TABLE_USERS, null, values);
        db.close();
    }

    // 🔹 GET NAME
    public String getNameByPhone(String phone) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name FROM " + TABLE_USERS + " WHERE phone=?",
                new String[]{phone}
        );

        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }

        cursor.close();
        return null;
    }

    // 🔹 CHECK USER
    public boolean userExists(String phone) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE phone=?",
                new String[]{phone}
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();

        return exists;
    }

    // 🔥 INSERT FOOD ORDER
    public void insertOrder(String details) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("details", details);

        db.insert(TABLE_ORDERS, null, values);
        db.close();
    }

    // 🔥 INSERT TABLE BOOKING (NEW)
    public void insertBooking(String name, String phone, String table, String time, String amount) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("table_no", table);
        values.put("time", time);
        values.put("amount", amount);

        db.insert(TABLE_BOOKINGS, null, values);
        db.close();
    }
}