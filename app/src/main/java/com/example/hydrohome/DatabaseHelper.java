package com.example.hydrohome;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper for HydroHome Delivery.
 * Creates the SQLite database "HydroHomeDB" with two tables:
 *   1. users  - stores admin login accounts
 *   2. orders - stores water delivery orders
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database name and version (version 2 adds the delivery_type column)
    private static final String DB_NAME = "HydroHomeDB";
    private static final int DB_VERSION = 2;

    // Orders table and column names
    public static final String TABLE_ORDERS = "orders";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "customer_name";
    public static final String COL_PHONE = "phone";
    public static final String COL_AREA = "area";
    public static final String COL_SIZE = "bottle_size";
    public static final String COL_QTY = "quantity";
    public static final String COL_DELIVERY = "delivery_type";
    public static final String COL_TOTAL = "total";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table 1: users (same idea as the instructor's example)
        db.execSQL("CREATE TABLE users (" +
                "username TEXT PRIMARY KEY, " +
                "password TEXT NOT NULL)");

        // Table 2: orders
        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_PHONE + " TEXT NOT NULL, " +
                COL_AREA + " TEXT NOT NULL, " +
                COL_SIZE + " TEXT NOT NULL, " +
                COL_QTY + " INTEGER NOT NULL, " +
                COL_DELIVERY + " TEXT NOT NULL, " +
                COL_TOTAL + " REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple approach for a student project: drop and recreate tables
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        onCreate(db);
    }

    // ---------------- USERS ----------------

    // Register a new user. Returns false if the username already exists.
    public boolean registerUser(String user, String pass) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", user);
        values.put("password", pass);
        return db.insert("users", null, values) != -1;
    }

    // Check login details. Returns true if username and password match.
    public boolean checkLogin(String user, String pass) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT username FROM users WHERE username=? AND password=?",
                new String[]{user, pass})) {
            return cursor.moveToFirst();
        }
    }

    // ---------------- ORDERS ----------------

    // Put all order fields into a ContentValues object (used by insert and update)
    private ContentValues orderValues(String name, String phone, String area, String size,
                                      int qty, String delivery, double total) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_PHONE, phone);
        values.put(COL_AREA, area);
        values.put(COL_SIZE, size);
        values.put(COL_QTY, qty);
        values.put(COL_DELIVERY, delivery);
        values.put(COL_TOTAL, total);
        return values;
    }

    // INSERT: add a new order. Returns the new order ID, or -1 on failure.
    public long insertOrder(String name, String phone, String area, String size,
                            int qty, String delivery, double total) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_ORDERS, null,
                orderValues(name, phone, area, size, qty, delivery, total));
    }

    // UPDATE: change an existing order by its ID. Returns true if a row changed.
    public boolean updateOrder(int id, String name, String phone, String area, String size,
                               int qty, String delivery, double total) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(TABLE_ORDERS,
                orderValues(name, phone, area, size, qty, delivery, total),
                COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // DELETE: remove an order by its ID. Returns true if a row was deleted.
    public boolean deleteOrder(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_ORDERS, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // SEARCH: get one order by its ID. The caller must close the Cursor.
    public Cursor getOrderById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS + " WHERE " + COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    // REPORT VIEW: get all orders, newest first. The caller must close the Cursor.
    public Cursor getAllOrders() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS +
                " ORDER BY " + COL_ID + " DESC", null);
    }

    // DASHBOARD: count how many orders are stored
    public int getOrderCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ORDERS, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // DASHBOARD: add up the total amount (OMR) of all orders
    public double getTotalRevenue() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT IFNULL(SUM(" + COL_TOTAL + "), 0) FROM " + TABLE_ORDERS, null)) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }
}
