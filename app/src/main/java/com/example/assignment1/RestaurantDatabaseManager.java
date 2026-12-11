package com.example.assignment1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class RestaurantDatabaseManager {
    // Database name and table names
    public static final String DB_NAME = "Assignment1Database";
    public static final String DB_TABLE = "Restaurant";
    public static final String DB_TABLE1 = "FoodDish";

    // Layout of Restaurant Table
    public static final int DB_VERSION = 5;
    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + DB_TABLE +
            " (Restaurant_ID String PRIMARY KEY, Name TEXT, Style_Of_Food TEXT, Location TEXT, " +
            "Minimum_Order_Charge DOUBLE, image_uri TEXT, is_active INTEGER DEFAULT 1);";

    private static final String CREATE_TABLE1 = "CREATE TABLE IF NOT EXISTS " + DB_TABLE1 +
            " (food_dish_ID String PRIMARY KEY, dish_name TEXT, restaurant TEXT, " +
            "main_ingredients TEXT, " + "price DOUBLE, image_uri TEXT, " +
            " is_active INTEGER DEFAULT 1);";

    // Declare Variables
    private SQLHelper helper; // helper creates/upgrades the database
    private SQLiteDatabase db; // db is the open connection
    private Context context; // context opens the database

    public RestaurantDatabaseManager(Context c) {
        this.context = c;
        helper = new SQLHelper(c);
        this.db = helper.getWritableDatabase();
    }

    // To open restaurant database
    public RestaurantDatabaseManager openReadable() throws android.database.SQLException {
        helper = new SQLHelper(context);
        db = helper.getReadableDatabase();
        return this;
    }

    // To close restaurant database
    public void close() {
        helper.close();
    }

    // To add rows the Restaurant table
    public boolean addRow(String id, String n, String sf, String loc, Double moc) {
        return addRow(id, n, sf, loc, moc, null);
    }

    // To add rows the Restaurant table including a restaurant image
    public boolean addRow(String id, String n, String sf, String loc, Double moc, String imageUri) {
        // lock the database object so only one thread writes at a time.
        synchronized(this.db) {

            // bundle the column values into a ContentValues object for the insert.
            ContentValues newRestaurantInfo = new ContentValues();
            newRestaurantInfo.put("Restaurant_ID", id);
            newRestaurantInfo.put("Name", n);
            newRestaurantInfo.put("Style_Of_Food", sf);
            newRestaurantInfo.put("Location", loc);
            newRestaurantInfo.put("Minimum_Order_Charge", moc);
            newRestaurantInfo.put("image_uri", imageUri);

            try {
                // insert the row; this throws an exception if it fails (e.g duplicate ID).
                db.insertOrThrow(DB_TABLE, null, newRestaurantInfo);
            } catch (Exception e) {
                // log the error and tell the caller the insert failed.
                Log.e("Error in inserting rows", e.toString());
                e.printStackTrace();
                return false;
            }
            //db.close();
            return true;
        }
    }

    // Generate the next available Restaurant ID.
    public String getNextRestaurantID() {

        SQLiteDatabase readableDB = helper.getReadableDatabase();

        int nextID = 1; // start checking IDs from 1 upwards.

        // keep looping until an unused ID is found.
        while (true) {
            // look for an existing restaurant that already uses this ID.
            Cursor cursor = readableDB.rawQuery(
                    "SELECT Restaurant_ID FROM " + DB_TABLE +
                            " WHERE Restaurant_ID = ?",
                    new String[]{String.valueOf(nextID)}
            );
            // true if a matching row was found.
            boolean idExists = cursor.moveToFirst();

            cursor.close();

            // if id is free, use it
            if (!idExists) {
                return String.valueOf(nextID);
            }

            nextID++; // if id is taken, try next number
        }
    }

    // To retrieve restaurant data from array
    public ArrayList<String> retrieveRowsRestaurant() {
        ArrayList<String> RestaurantInfoRows = new ArrayList<>();
        // the columns to read from the Restaurant table.
        String[] columns = new String[] {
                "Restaurant_ID", "Name", "Style_Of_Food",
                "Location", "Minimum_Order_Charge", "is_active"
        };

        // query (request for) every row, sorted by ID ascending as a number.
        Cursor cursor = db.query(
                DB_TABLE,
                columns,
                null,
                null,
                null,
                null,
                "CAST(Restaurant_ID AS INTEGER) ASC"
        );

        try {
            // turn each row into a 'id|name|style|location|minimumCharge|status' string.
            while (cursor.moveToNext()) {
                // a NULL value counts as active
                boolean isActive = cursor.isNull(5) || cursor.getInt(5) == 1;

                String record = "";
                record = cursor.getString(0) + "|"
                        + cursor.getString(1) + "|"
                        + cursor.getString(2) + "|"
                        + cursor.getString(3) + "|"
                        + cursor.getDouble(4) + "|"
                        + (isActive ? "Active" : "Inactive");

                RestaurantInfoRows.add(record);
            }
        } finally {
            cursor.close(); // close cursor to free resources
        }
        // return a list of restaurant records, with each restaurant formatted as a single string.
        return RestaurantInfoRows;
    }

    // To clear records of Restaurant
    public void clearRecordsRestaurant() {
        db = helper.getWritableDatabase();
        db.delete(DB_TABLE, null, null);
    }

    // To Update database to show restaurant rows
    public int updateRowsRestaurant(String id, String n, String sf, String loc, Double moc, String imageUri) {
        ContentValues values = new ContentValues();

        values.put("Name", n);
        values.put("Style_Of_Food", sf);
        values.put("Location", loc);
        values.put("Minimum_Order_Charge", moc);
        values.put("image_uri", imageUri);

        int rowsUpdated = db.update(
                DB_TABLE, // name of table being updated
                values, // name, style of food, location, min order charge, image
                "Restaurant_ID = ?", // decided which rows get updated, ? is placeholder
                new String[]{id} // supplies actual id to replace placeholder
        );

        // log an error if no rows changed
        if (rowsUpdated == 0) {
            Log.e("RestaurantDatabase", "No restaurant found with ID: " + id);
        }
        return rowsUpdated;
    }

    // Save a confirmed customer order to the CustomerOrders table.
    public long saveCustomerOrder(String customerUsername, String orderDate,
                                  String orderDetails, double total) {
        // open the database for writing
        SQLiteDatabase writableDB = helper.getWritableDatabase();

        // store the order's details as column value
        ContentValues values = new ContentValues();
        values.put("customer_username", customerUsername);
        values.put("order_date", orderDate);
        values.put("order_details", orderDetails);
        values.put("total", total);

        // insert the row and return its new row ID (-1 if it failed)
        return writableDB.insert("CustomerOrders", null, values);
    }

    // Retrieve all saved orders for a customer, newest orders first.
    public ArrayList<String> retrieveCustomerOrders(String customerUsername) {
        ArrayList<String> orders = new ArrayList<>();
        SQLiteDatabase readableDB = helper.getReadableDatabase();

        // query (request for) every row, sorted by ID as a number in decending order (newest orders first)
        Cursor cursor = readableDB.query(
                "CustomerOrders", //
                new String[]{"order_id", "order_date", "order_details", "total"},
                "customer_username = ?",
                new String[]{customerUsername},
                null,
                null,
                "order_id DESC"
        );

        try { // try reading all the matching orders one by one.
            while (cursor.moveToNext()) { // move to next order until no orders left
                // grab order, date, items, and total from the current row
                String order = "Order #" + cursor.getInt(0)
                        + "\nDate: " + cursor.getString(1)
                        + "\nItems: " + cursor.getString(2)
                        + "\nTotal: $" + String.format(java.util.Locale.getDefault(), "%.2f", cursor.getDouble(3));
                orders.add(order); // convert row into multi-line text block and add it to the orders list.
            }
        } finally {
            cursor.close();
        }
        return orders;
    }

    // Retrieve the dish image and its restaurant logo for displaying past orders.
    public Cursor getDishAndRestaurantImages(String dishName) {
        SQLiteDatabase readableDB = helper.getReadableDatabase();
        // Join FoodDish to Restaurant (names matched ignoring case) to get the dish image, restaurant name and logo.
        String query = "SELECT FoodDish.image_uri AS dish_image_uri, " +
                "FoodDish.restaurant AS restaurant_name, " +
                "Restaurant.image_uri AS restaurant_image_uri " +
                "FROM FoodDish LEFT JOIN Restaurant " +
                "ON LOWER(Restaurant.Name) = LOWER(FoodDish.restaurant) " +
                "WHERE LOWER(FoodDish.dish_name) = LOWER(?) LIMIT 1";
        // Run the query for the given dish name and return the result cursor.
        return readableDB.rawQuery(query, new String[]{dishName});
    }

    // Inner helper that creates the database and upgrades it when the version number changes.
    public class SQLHelper extends SQLiteOpenHelper {
        // Constructor: passes the database name and version to Android's helper.
        public SQLHelper (Context c) {
            super(c, DB_NAME, null, DB_VERSION);
        }

        // Called the first time the database is created: builds all three tables.
        @Override
        public void onCreate(SQLiteDatabase db) {

            // create the Restaurant and FoodDish tables.
            db.execSQL(CREATE_TABLE);
            db.execSQL(CREATE_TABLE1);

            // create CustomerOrders table
            db.execSQL("CREATE TABLE IF NOT EXISTS CustomerOrders (" +
                    "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_username TEXT NOT NULL, " +
                    "order_date TEXT NOT NULL, " +
                    "order_details TEXT NOT NULL, " +
                    "total DOUBLE NOT NULL);");

            // make sure both tables have the is_active column
            ensureRestaurantActiveColumn(db);
            FoodDishDatabaseManager.ensureFoodDishActiveColumn(db);
        }

        // When DB_VERSION increases, updates an older database without deleting its data.
        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // add new columns without deleting existing records
            if (oldVersion < 5) {

                // create CustomerOrders table
                db.execSQL("CREATE TABLE IF NOT EXISTS CustomerOrders (" +
                        "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "customer_username TEXT NOT NULL, " +
                        "order_date TEXT NOT NULL, " +
                        "order_details TEXT NOT NULL, " +
                        "total DOUBLE NOT NULL);");
            }

            // ensure customer order history exists for users upgrading an existing database.
            db.execSQL("CREATE TABLE IF NOT EXISTS CustomerOrders (" +
                    "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_username TEXT NOT NULL, " +
                    "order_date TEXT NOT NULL, " +
                    "order_details TEXT NOT NULL, " +
                    "total DOUBLE NOT NULL);");

            // run onCreate again to make sure every table exists and has the is_active column
            onCreate(db);
        }

        // To check whether a column already exists before adding it
        private void addColumnIfMissing(SQLiteDatabase db, String table, String column, String type) {
            // ask SQLite for the list of columns in the table.
            Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            boolean columnExists = false;

            try {
                // look through the columns for one with the requested name.
                while (cursor.moveToNext()) {
                    if (column.equalsIgnoreCase(cursor.getString(cursor.getColumnIndexOrThrow("name")))) {
                        columnExists = true;
                        break;
                    }
                }
            } finally {
                cursor.close();
            }

            if (!columnExists) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
            }
        }
    }

    // Make sure the Restaurant table has an is_active column and no restaurant has a NULL value
    public static void ensureRestaurantActiveColumn(SQLiteDatabase db) {
        if (!columnExists(db, DB_TABLE, "is_active")) {
            db.execSQL("ALTER TABLE " + DB_TABLE + " ADD COLUMN is_active INTEGER DEFAULT 1");
        }
        // existing restaurants become active
        db.execSQL("UPDATE " + DB_TABLE + " SET is_active = 1 WHERE is_active IS NULL");
    }

    // Checks whether a column exists in the Restaurant table
    private static boolean columnExists(SQLiteDatabase db, String table, String column) {
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        try {
            while (cursor.moveToNext()) {
                if (column.equalsIgnoreCase(cursor.getString(cursor.getColumnIndexOrThrow("name")))) {
                    return true;
                }
            }
        } finally {
            cursor.close();
        }
        return false;
    }

    // Mark a restaurant as active (1) or inactive (0)
    public int setRestaurantActive(String id, boolean active) {
        ContentValues values = new ContentValues();
        values.put("is_active", active ? 1 : 0);
        return db.update(DB_TABLE, values, "Restaurant_ID = ?", new String[]{id});
    }

    // Only the restaurants customers are allowed to see
    public Cursor getActiveResRecords() {
        SQLiteDatabase readable = helper.getReadableDatabase();
        return readable.rawQuery("SELECT * FROM " + DB_TABLE +
                " WHERE COALESCE(CAST(is_active AS INTEGER), 1) = 1" +
                " ORDER BY CAST(Restaurant_ID AS INTEGER) ASC", null);
    }

    // To gather all records of restaurant Database
    public Cursor getAllResRecords() {
        SQLiteDatabase db = this.helper.getReadableDatabase();
        // select every restaurant row, sorted by ID as a number.
        return db.rawQuery("SELECT * FROM " + DB_TABLE  +
                " ORDER BY CAST(Restaurant_ID AS INTEGER) ASC", null);
    }

    // Returns the single restaurant row that matches the given ID.
    public Cursor getResByID(String resID) {
        SQLiteDatabase db = this.helper.getReadableDatabase();

        return db.query(
                DB_TABLE,
                null,
                "Restaurant_ID = ?",
                new String[]{resID},
                null,
                null,
                null
        );
    }

    // To delete restaurant records based on restaurant ID
    public int deleteRes(String resID) {
        SQLiteDatabase db = this.helper.getWritableDatabase();

        // Delete the row with this ID and return how many rows were removed.
        return db.delete(
                DB_TABLE,
                "Restaurant_ID = ?",
                new String[]{resID}
        );
    }
}