package com.example.assignment1;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class DatabaseSeeder {

    private static final String TAG = "DatabaseSeeder";
    private static final String DRAWABLE_LINK = "android.resource://com.example.assignment1/drawable/";

    // Prevent the constructor from being used.
    private DatabaseSeeder() {
    }

    // Build the image link for a picture in the drawable folder.
    private static String drawableLink(String imageName) {
        return DRAWABLE_LINK + imageName;
    }

    // Insert sample records when the database is first created.
    public static void seedDatabase(SQLiteDatabase db) {

        Log.d(TAG, "Checking sample database records...");

        // Insert sample restaurants.
        seedRestaurants(db);

        // Insert sample food and dish records.
        seedFoodDishes(db);

        Log.d(TAG, "Sample database records checked.");
    }

    // Populate the Restaurant table.
    private static void seedRestaurants(SQLiteDatabase db) {

        insertRestaurant(
                db,
                "1",
                "Krusty Krab",
                "Fast",
                "Bikini Bottom",
                4.00,
                true, // active: visible to customers
                drawableLink("krusty_krab_logo")
        );

        insertRestaurant(
                db,
                "2",
                "Woolworths",
                "Salad",
                "Narellan",
                10.00,
                true, // active: visible to customers
                drawableLink("woolies_logo")
        );

        insertRestaurant(
                db,
                "3",
                "Thai Paragon",
                "Thai",
                "Gregory Hills",
                10.00,
                true, // active: visible to customers
                drawableLink("thai_paragon_logo")
        );

        insertRestaurant(
                db,
                "4",
                "Coles",
                "Fast Food",
                "Sydney",
                10.00,
                false, // inactive: hidden from customers until the admin activates it
                drawableLink("coles_logo")
        );
    }

    // Populate the FoodDish table.
    private static void seedFoodDishes(SQLiteDatabase db) {

        insertFoodDish(
                db,
                "1",
                "Krabby Patty",
                "Krusty Krab",
                "Beef patty, lettuce, tomato, cheese and burger sauce",
                4.00,
                true, // active: visible to customers
                drawableLink("krabby_patty")
        );

        insertFoodDish(
                db,
                "2",
                "Cucumber and Tomato Salad",
                "Thai Paragon",
                "Cucumber, tomato and salad dressing",
                3.00,
                true, // active: visible to customers
                drawableLink("cucumber_tomato_salad")
        );

        insertFoodDish(
                db,
                "3",
                "Chilli Basil Fried Rice",
                "Thai Paragon",
                "Rice, chilli, basil, vegetables and egg",
                19.10,
                true, // active: visible to customers
                drawableLink("chilli_basil_fried_rice")
        );

        insertFoodDish(
                db,
                "4",
                "Chicken and Tomato Pasta",
                "Coles",
                "Chicken, pasta, tomato and herbs",
                3.50,
                false, // inactive: hidden from customers until the admin activates it
                drawableLink("chicken_tomato_pasta")
        );

        insertFoodDish(
                db,
                "5",
                "Pad Thai",
                "Thai Paragon",
                "Rice noodles, Pad Thai sauce, Egg, tofu, Bean sprouts, onions & peanuts",
                23.90,
                false, // inactive: hidden from customers until the admin activates it
                drawableLink("pad_thai")
        );
    }

    // Insert a restaurant without overwriting an existing record.
    private static void insertRestaurant(
            SQLiteDatabase db,
            String id,
            String name,
            String foodStyle,
            String location,
            double minimumOrderCharge,
            boolean isActive,
            String imageLink) {

        ContentValues values = new ContentValues();

        values.put("Restaurant_ID", id);
        values.put("Name", name);
        values.put("Style_Of_Food", foodStyle);
        values.put("Location", location);
        values.put("Minimum_Order_Charge", minimumOrderCharge);
        values.put("image_uri", imageLink); // link to the restaurant's logo
        values.put("is_active", isActive ? 1 : 0); // 1 = active, 0 = inactive

        long result = db.insertWithOnConflict(
                "Restaurant",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE // keep the existing record if the ID is already used
        );

        Log.d(TAG, "Restaurant: " + name + ", active: " + isActive + ", result: " + result);
    }

    // Insert a food/dish without overwriting an existing record.
    private static void insertFoodDish(
            SQLiteDatabase db,
            String id,
            String dishName,
            String restaurant,
            String ingredients,
            double price,
            boolean isActive,
            String imageLink) {

        ContentValues values = new ContentValues();

        values.put("food_dish_ID", id);
        values.put("dish_name", dishName);
        values.put("restaurant", restaurant);
        values.put("main_ingredients", ingredients);
        values.put("price", price);
        values.put("image_uri", imageLink); // link to the dish's picture
        values.put("is_active", isActive ? 1 : 0); // 1 = active, 0 = inactive

        long result = db.insertWithOnConflict(
                "FoodDish",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE // keep the existing record if the ID is already used
        );

        Log.d(TAG, "Food/Dish: " + dishName + ", active: " + isActive + ", result: " + result);
    }
}