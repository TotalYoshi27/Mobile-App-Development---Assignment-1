
package com.example.assignment1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.hardware.camera2.CameraExtensionSession;
import android.util.Log;

import java.util.ArrayList;

public class RestaurantDataBaseManager {
    public static final String DB_NAME = "Assignment1Database";
    public static final String DB_TABLE = "Restaurant";
    public static final String DB_TABLE1 = "FoodDish";


    // Layout of Restaurant Table
    public static final int DB_VERSION = 3;
    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + DB_TABLE +
            " (Restaurant_ID String PRIMARY KEY, Name TEXT, Style_Of_Food TEXT, Location TEXT, " +
            "Minimum_Order_Charge DOUBLE, image_uri TEXT);";

    private static final String CREATE_TABLE1 = "CREATE TABLE IF NOT EXISTS " + DB_TABLE1 +
            " (food_dish_ID String PRIMARY KEY, dish_name TEXT, restaurant TEXT, " +
            "main_ingredients TEXT, " + "price DOUBLE, image_uri TEXT);";

    // Declare Variables
    private SQLHelper helper;
    private SQLiteDatabase db;
    private Context context;

    public RestaurantDataBaseManager(Context c) {
        this.context = c;
        helper = new SQLHelper(c);
        this.db = helper.getWritableDatabase();
    }

    // To Open restaurant database
    public RestaurantDataBaseManager openReadable() throws android.database.SQLException {
        helper = new SQLHelper(context);
        db = helper.getReadableDatabase();
        return this;
    }

    // To Close restaurant database
    public void close() {

        helper.close();
    }

    //To add rows the Restaurant table
    public boolean addRow(String id, String n, String sf, String loc, Double moc) {
        return addRow(id, n, sf, loc, moc, null);
    }

    // To add rows the Restaurant table including a restaurant image
    public boolean addRow(String id, String n, String sf, String loc, Double moc, String imageUri) {
        synchronized(this.db) {

            ContentValues newRestaurantInfo = new ContentValues();
            newRestaurantInfo.put("Restaurant_ID", id);
            newRestaurantInfo.put("Name", n);
            newRestaurantInfo.put("Style_Of_Food", sf);
            newRestaurantInfo.put("Location", loc);
            newRestaurantInfo.put("Minimum_Order_Charge", moc);
            newRestaurantInfo.put("image_uri", imageUri);

            try {
                db.insertOrThrow(DB_TABLE, null, newRestaurantInfo);
            } catch (Exception e) {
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

        int nextID = 1;

        while (true) {

            Cursor cursor = readableDB.rawQuery(
                    "SELECT Restaurant_ID FROM " + DB_TABLE +
                            " WHERE Restaurant_ID = ?",
                    new String[]{String.valueOf(nextID)}
            );

            boolean idExists = cursor.moveToFirst();

            cursor.close();

            if (!idExists) {
                return String.valueOf(nextID);
            }

            nextID++;
        }
    }


    // To retrieve restaurant data from array - Original
    /*
    public ArrayList<String> retrieveRowsRestaurant() {
        ArrayList<String> RestaurantInfoRows = new ArrayList<>();;
        String[] columns = new String[] {"Restaurant_ID", "Name", "Style_Of_Food", "Location", "Minimum_Order_Charge"};
        Cursor cursor = db.query(DB_TABLE, columns, null, null, null, null, null);
        cursor.moveToFirst();

        while (cursor.isAfterLast() == false) {
            String record = "";
            record = record + cursor.getInt(0) + ", " + cursor.getString(1) + ", " + cursor.getString(2) + ", " + cursor.getString(3) + ", "
                    + cursor.getDouble(4) + "\n";
            RestaurantInfoRows.add(record);
            cursor.moveToNext();
        }
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
        return RestaurantInfoRows;
    }
    */

    // To retrieve restaurant data from array
    public ArrayList<String> retrieveRowsRestaurant() {
        ArrayList<String> RestaurantInfoRows = new ArrayList<>();
        String[] columns = new String[] {
                "Restaurant_ID", "Name", "Style_Of_Food",
                "Location", "Minimum_Order_Charge"
        };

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
            while (cursor.moveToNext()) {
                String record = "";
                record = cursor.getString(0) + "|"
                        + cursor.getString(1) + "|"
                        + cursor.getString(2) + "|"
                        + cursor.getString(3) + "|"
                        + cursor.getDouble(4);

                RestaurantInfoRows.add(record);
            }
        } finally {
            cursor.close();
        }

        return RestaurantInfoRows;
    }

    // To clear records of Restaurant
    public void clearRecordsRestaurant()
    {
        db = helper.getWritableDatabase();
        db.delete(DB_TABLE, null, null);
    }

    // To Update database to show restaurant rows - Original
    /*
    public void updateRowsRestaurant(String id, String n, String sf, String loc, Double moc){
        ContentValues values = new ContentValues();

        values.put("Name", n);
        values.put("Style_Of_Food", sf);
        values.put("Location", loc);
        values.put("Minimum_Order_Charge", moc);

        int rowsUpdated = db.update(DB_TABLE, values, "code = " + id, null);

    }
    */

    // To Update database to show restaurant rows
    public int updateRowsRestaurant(String id, String n, String sf, String loc, Double moc) {
        ContentValues values = new ContentValues();

        values.put("Name", n);
        values.put("Style_Of_Food", sf);
        values.put("Location", loc);
        values.put("Minimum_Order_Charge", moc);

        int rowsUpdated = db.update(
                DB_TABLE,
                values,
                "Restaurant_ID = ?",
                new String[]{id}
        );

        if (rowsUpdated == 0) {
            Log.e("RestaurantDatabase", "No restaurant found with ID: " + id);
        }

        return rowsUpdated;
    }

    // To Update database to show restaurant rows including a restaurant image
    public int updateRowsRestaurant(String id, String n, String sf, String loc, Double moc, String imageUri) {
        ContentValues values = new ContentValues();

        values.put("Name", n);
        values.put("Style_Of_Food", sf);
        values.put("Location", loc);
        values.put("Minimum_Order_Charge", moc);
        values.put("image_uri", imageUri);

        int rowsUpdated = db.update(
                DB_TABLE,
                values,
                "Restaurant_ID = ?",
                new String[]{id}
        );

        if (rowsUpdated == 0) {
            Log.e("RestaurantDatabase", "No restaurant found with ID: " + id);
        }

        return rowsUpdated;
    }

    // Save a confirmed customer order to the CustomerOrders table.
    public long saveCustomerOrder(String customerUsername, String orderDate,
                                  String orderDetails, double total) {
        SQLiteDatabase writableDB = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("customer_username", customerUsername);
        values.put("order_date", orderDate);
        values.put("order_details", orderDetails);
        values.put("total", total);
        return writableDB.insert("CustomerOrders", null, values);
    }

    // Retrieve all saved orders for a customer, newest orders first.
    public ArrayList<String> retrieveCustomerOrders(String customerUsername) {
        ArrayList<String> orders = new ArrayList<>();
        SQLiteDatabase readableDB = helper.getReadableDatabase();

        Cursor cursor = readableDB.query(
                "CustomerOrders",
                new String[]{"order_id", "order_date", "order_details", "total"},
                "customer_username = ?",
                new String[]{customerUsername},
                null,
                null,
                "order_id DESC"
        );

        try {
            while (cursor.moveToNext()) {
                String order = "Order #" + cursor.getInt(0)
                        + "\nDate: " + cursor.getString(1)
                        + "\nItems: " + cursor.getString(2)
                        + "\nTotal: $" + String.format(java.util.Locale.getDefault(), "%.2f", cursor.getDouble(3));
                orders.add(order);
            }
        } finally {
            cursor.close();
        }

        return orders;
    }


    // Retrieve the dish image and its restaurant logo for displaying past orders.
    public Cursor getDishAndRestaurantImages(String dishName) {
        SQLiteDatabase readableDB = helper.getReadableDatabase();
        String query = "SELECT FoodDish.image_uri AS dish_image_uri, " +
                "FoodDish.restaurant AS restaurant_name, " +
                "Restaurant.image_uri AS restaurant_image_uri " +
                "FROM FoodDish LEFT JOIN Restaurant " +
                "ON LOWER(Restaurant.Name) = LOWER(FoodDish.restaurant) " +
                "WHERE LOWER(FoodDish.dish_name) = LOWER(?) LIMIT 1";
        return readableDB.rawQuery(query, new String[]{dishName});
    }

    public class SQLHelper extends SQLiteOpenHelper {
        public SQLHelper (Context c) {
            super(c, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {

            db.execSQL(CREATE_TABLE);
            db.execSQL(CREATE_TABLE1);

            // Create CustomerOrders table
            db.execSQL("CREATE TABLE IF NOT EXISTS CustomerOrders (" +
                    "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_username TEXT NOT NULL, " +
                    "order_date TEXT NOT NULL, " +
                    "order_details TEXT NOT NULL, " +
                    "total DOUBLE NOT NULL);");

        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // Add new columns without deleting existing records
            if (oldVersion < 2) {

                addColumnIfMissing(db, DB_TABLE, "image_uri", "TEXT");
                addColumnIfMissing(db, DB_TABLE1, "image_uri", "TEXT");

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

            onCreate(db);
        }

        // To check whether a column already exists before adding it
        private void addColumnIfMissing(SQLiteDatabase db, String table, String column, String type) {

            Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            boolean columnExists = false;

            try {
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

    // To gather all records of restaurant Database
    public Cursor getAllResRecords() {
        SQLiteDatabase db = this.helper.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + DB_TABLE  +
                " ORDER BY CAST(Restaurant_ID AS INTEGER) ASC", null);
    }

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

        return db.delete(
                DB_TABLE,
                "Restaurant_ID = ?",
                new String[]{resID}
        );
    }

    /* Attempt at updating restaurant records based on restaurant ID
    public int updateRes (String resID, ContentValues values) {
        SQLiteDatabase db = this.helper.getWritableDatabase();
        return db.update(DB_TABLE)
    }
     */
    /* Attempt at deleting restaurant records based on restaurant ID
    public int deleteRes(String resID) {
        SQLiteDatabase db = this.helper.getWritableDatabase();
        return db.delete()
    }
     */
}
