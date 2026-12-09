
package com.example.assignment1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class FoodDishDatabaseManager {
    // Database name and table names
    public static final String DB_NAME1 = "Assignment1Database";
    public static final String DB_TABLE1 = "FoodDish";

    // Layout of FoodDish Table
    public static final int DB_VERSION = 3;
    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + DB_TABLE1 +
            " (food_dish_ID String PRIMARY KEY, dish_name TEXT, restaurant TEXT, " +
            "main_ingredients TEXT, price DOUBLE, image_uri TEXT);";

    // Declare Variables
    private FoodDishDatabaseManager.SQLHelper helper;
    private SQLiteDatabase db;
    private Context context;

    public FoodDishDatabaseManager(Context c) {
        this.context = c;
        helper = new FoodDishDatabaseManager.SQLHelper(c);
        this.db = helper.getWritableDatabase();
    }

    // To open FoodDish database
    public FoodDishDatabaseManager openReadable() throws android.database.SQLException {
        helper = new FoodDishDatabaseManager.SQLHelper(context);
        db = helper.getReadableDatabase();
        return this;
    }

    // To close FoodDish Database
    public void close() {
        helper.close();
    }

    //To add rows for the FoodDish table
    public boolean addRowFoodDish(String id, String dn, String res, String ingredients, Double price) {
        return addRowFoodDish(id, dn, res, ingredients, price, null);
    }

    // To add rows for the FoodDish table including an image
    public boolean addRowFoodDish(String id, String dn, String res, String ingredients, Double price, String imageUri) {
        // lock the database object so only one thread writes at a time
        synchronized(this.db) {

            // bundle the column values into a ContentValues object for the insert.
            ContentValues newFoodDishInfo = new ContentValues();
            newFoodDishInfo.put("food_dish_ID", id);
            newFoodDishInfo.put("dish_name", dn);
            newFoodDishInfo.put("restaurant", res);
            newFoodDishInfo.put("main_ingredients", ingredients);
            newFoodDishInfo.put("price", price);
            newFoodDishInfo.put("image_uri", imageUri);

            try {
                // insert the row; this throws an exception if it fails (e.g duplicate ID).
                db.insertOrThrow(DB_TABLE1, null, newFoodDishInfo);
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

    // Generate the next available Food/Dish ID.
    public String getNextFoodDishID() {

        SQLiteDatabase readableDB = helper.getReadableDatabase();

        int nextID = 1; // start checking IDs from 1 upwards.

        // keep looping until an unused ID is found.
        while (true) {
            // look for an existing fooddish that already uses this ID.
            Cursor cursor = readableDB.rawQuery(
                    "SELECT food_dish_ID FROM " + DB_TABLE1 +
                            " WHERE food_dish_ID = ?",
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

    // To retrieve foodDish data from array
    public ArrayList<String> retrieveRowsFoodDish() {

        ArrayList<String> foodDishInfoRows = new ArrayList<>();
        // the columns to read from the FoodDish table.
        String[] columns = new String[]{
                "food_dish_ID",
                "dish_name",
                "restaurant",
                "main_ingredients",
                "price"
        };

        // query (request for) every row, sorted by ID ascending as a number.
        Cursor cursor = db.query(
                DB_TABLE1,
                columns,
                null,
                null,
                null,
                null,
                "CAST(food_dish_ID AS INTEGER) ASC"
        );

        try {
            // turn each row into a 'id|name|restaurant|ingredients|price' string.
            while (cursor.moveToNext()) {
                String dishRecord =
                        cursor.getString(0) + "|" +
                                cursor.getString(1) + "|" +
                                cursor.getString(2) + "|" +
                                cursor.getString(3) + "|" +
                                cursor.getDouble(4);

                foodDishInfoRows.add(dishRecord);
            }
        } finally {
            cursor.close(); // close cursor to free resources
        }
        // return a list of fooddish records, with each fooddish formatted as a single string.
        return foodDishInfoRows;
    }

    // To clear records of FoodDish
    public void clearRecords() {
        db = helper.getWritableDatabase();
        db.delete(DB_TABLE1, null, null);
    }

    // To Update database to show foodDish rows
    public int updateFoodDishRows(String id, String dn, String res, String ingred, Double price, String imageUri){
        ContentValues values = new ContentValues();

        values.put("dish_name", dn);
        values.put("restaurant", res);
        values.put("main_ingredients", ingred);
        values.put("price", price);
        values.put("image_uri", imageUri);

        int rowsUpdated = db.update(
                DB_TABLE1, // name of table being updated
                values, // name, restaurant, main ingredients, price, image
                "food_dish_ID = ?", // decided which rows get updated, ? is placeholder
                new String[]{id} // supplies actual id to replace placeholder
        );

        // log an error if no rows changed
        if (rowsUpdated == 0) {
            Log.e("FoodDishDatabase", "No Food/Dish found with ID: " + id);
        }
        return rowsUpdated;
    }
    // Inner helper that creates the database and upgrades it when the version number changes.
    public class SQLHelper extends SQLiteOpenHelper {
        // Constructor: passes the database name and version to Android's helper.
        public SQLHelper (Context c) {
            super(c, DB_NAME1, null, DB_VERSION);
        }

        // Called the first time the database is created: builds all three tables.
        @Override
        public void onCreate(SQLiteDatabase db) {

            // Create the FoodDish table.
            db.execSQL(CREATE_TABLE);

            // Create Restaurant table if it does not already exist
            db.execSQL("CREATE TABLE IF NOT EXISTS Restaurant (" +
                    "Restaurant_ID String PRIMARY KEY, Name TEXT, Style_Of_Food TEXT, Location TEXT, " +
                    "Minimum_Order_Charge DOUBLE, image_uri TEXT);");

            // Create CustomerOrders table if it does not already exist
            db.execSQL("CREATE TABLE IF NOT EXISTS CustomerOrders (" +
                    "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_username TEXT NOT NULL, " +
                    "order_date TEXT NOT NULL, " +
                    "order_details TEXT NOT NULL, " +
                    "total DOUBLE NOT NULL);");
        }

        // Called when DB_VERSION increases: updates an older database without deleting its data.
        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

            // write a warning to Logcat noting that an upgrade is happening.
            Log.w("FoodDish table", "Upgrading database to add image and order history columns");

            // add image column to existing FoodDish table
            if (oldVersion < 2) {
                addColumnIfMissing(db, DB_TABLE1, "image_uri", "TEXT");
                addColumnIfMissing(db, "Restaurant", "image_uri", "TEXT");

                // Create CustomerOrders table
                db.execSQL("CREATE TABLE IF NOT EXISTS CustomerOrders (" +
                        "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "customer_username TEXT NOT NULL, " +
                        "order_date TEXT NOT NULL, " +
                        "order_details TEXT NOT NULL, " +
                        "total DOUBLE NOT NULL);");
            }

            // Ensure customer order history exists for users upgrading an existing database.
            db.execSQL("CREATE TABLE IF NOT EXISTS CustomerOrders (" +
                    "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_username TEXT NOT NULL, " +
                    "order_date TEXT NOT NULL, " +
                    "order_details TEXT NOT NULL, " +
                    "total DOUBLE NOT NULL);");

            onCreate(db); // run onCreate again to make sure every table exists
        }

        // To check whether a column already exists before adding it
        private void addColumnIfMissing(SQLiteDatabase db, String table, String column, String type) {

            // Ask SQLite for the list of columns in the table.
            Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            boolean columnExists = false;

            try {
                // Look through the columns for one with the requested name.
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

    // To gather all records of foodDish Database
    public Cursor getAllFoodDishRecords() {
        SQLiteDatabase db = this.helper.getReadableDatabase();
        // select every dish row, sorted by ID as a number.
        return db.rawQuery("SELECT * FROM " + DB_TABLE1  +
                " ORDER BY CAST(food_dish_ID AS INTEGER) ASC", null);
    }

    // To retrieve a Food/Dish record based on its ID
    public Cursor getFoodDishByID(String foodDishID) {
        SQLiteDatabase db = this.helper.getReadableDatabase();

        return db.query(
                DB_TABLE1,
                null,
                "food_dish_ID = ?",
                new String[]{foodDishID},
                null,
                null,
                null
        );
    }

    // To delete Food/Dish records based on Food/Dish ID
    public int deleteFoodDish(String foodDishID) {
        SQLiteDatabase db = this.helper.getWritableDatabase();

        // Delete the row with this ID and return how many rows were removed.
        return db.delete(
                DB_TABLE1,
                "food_dish_ID = ?",
                new String[]{foodDishID}
        );
    }
}
