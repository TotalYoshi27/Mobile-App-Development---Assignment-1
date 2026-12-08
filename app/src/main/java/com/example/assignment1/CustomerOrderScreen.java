
package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AlertDialog;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.widget.ImageView;
import android.widget.ScrollView;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.bumptech.glide.Glide;

public class CustomerOrderScreen extends AppCompatActivity {

    private LinearLayout menuContainer;
    private TextView cartSummary;

    private FoodDishDatabaseManager foodDatabase;
    private RestaurantDatabaseManager restaurantDatabase;

    private final Map<String, RestaurantInfo> restaurants =
            new LinkedHashMap<>();

    private final Map<String, CartItem> cart =
            new LinkedHashMap<>();

    private double orderTotal = 0.0;
    private int totalItems = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_order_screen);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        menuContainer = findViewById(R.id.menuContainer);
        cartSummary = findViewById(R.id.cartSummary);

        // Initialise the database managers.
        restaurantDatabase =
                new RestaurantDatabaseManager(this);

        foodDatabase =
                new FoodDishDatabaseManager(this);

        // Load the restaurant and food records.
        loadRestaurants();
        loadFoodDishes();

        Button confirmButton =
                findViewById(R.id.confirmOrderBtn);

        confirmButton.setOnClickListener(v -> reviewOrder());
    }

    // Load restaurant records from the Restaurant table.
    private void loadRestaurants() {

        Cursor cursor = restaurantDatabase.getAllResRecords();

        try {
            while (cursor.moveToNext()) {

                String id = cursor.getString(
                        cursor.getColumnIndexOrThrow("Restaurant_ID"));

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("Name"));

                String style = cursor.getString(
                        cursor.getColumnIndexOrThrow("Style_Of_Food"));

                String location = cursor.getString(
                        cursor.getColumnIndexOrThrow("Location"));

                double minimumCharge = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("Minimum_Order_Charge"));

                String imageUri = cursor.getString(
                        cursor.getColumnIndexOrThrow("image_uri"));

                RestaurantInfo restaurant = new RestaurantInfo(
                        id, name, style, location, minimumCharge, imageUri
                );

                // Allow matching by either Restaurant ID or Name.
                restaurants.put(id.trim().toLowerCase(Locale.ROOT),
                        restaurant);

                restaurants.put(name.trim().toLowerCase(Locale.ROOT),
                        restaurant);
            }
        } finally {
            cursor.close();
        }
    }

    // Handle customer menu navigation.
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.CustomerHome) {
            Intent nextIntent = new Intent(CustomerOrderScreen.this, CustomerMainScreen.class);
            nextIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(nextIntent);
            finish();
            return true;
        } else if (id == R.id.customerLogout) {
            Intent nextIntent = new Intent(CustomerOrderScreen.this, LoginScreen.class);
            nextIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(nextIntent);
            finish();
            return true;
        } else if (id == R.id.viewOrder) {
            Intent nextIntent = new Intent(CustomerOrderScreen.this, CustomerPastOrderScreen.class);
            startActivity(nextIntent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Return the fallback image for each restaurant.
    private int getRestaurantFallbackImage(String restaurantName) {

        if (restaurantName == null) {
            return android.R.drawable.ic_menu_gallery;
        }

        String normalized = restaurantName.trim().toLowerCase(Locale.ROOT);

        if (normalized.contains("krusty")
                || normalized.contains("krab")) {

            return R.drawable.krusty_krab_logo;

        } else if (normalized.contains("woolworth")
                || normalized.contains("woolies")) {

            return R.drawable.woolies_logo;

        } else if (normalized.contains("thai paragon")) {

            return R.drawable.thai_paragon_logo;
        }

        return android.R.drawable.ic_menu_gallery;
    }

    // Convert dp measurements into pixels.
    private int dpToPx(int dp) {
        return (int) (
                dp * getResources().getDisplayMetrics().density
        );
    }

    // Load Food/Dish records from the FoodDish table.
    private void loadFoodDishes() {

        Cursor cursor = foodDatabase.getAllFoodDishRecords();

        try {
            while (cursor.moveToNext()) {

                String dishID = cursor.getString(
                        cursor.getColumnIndexOrThrow("food_dish_ID"));

                String dishName = cursor.getString(
                        cursor.getColumnIndexOrThrow("dish_name"));

                String restaurantReference = cursor.getString(
                        cursor.getColumnIndexOrThrow("restaurant"));

                String ingredients = cursor.getString(
                        cursor.getColumnIndexOrThrow("main_ingredients"));

                double price = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("price"));

                // Retrieve the food/dish image.
                String dishImageUri = cursor.getString(
                        cursor.getColumnIndexOrThrow("image_uri"));

                // Find the corresponding restaurant.
                RestaurantInfo restaurant = null;

                if (restaurantReference != null) {
                    restaurant = restaurants.get(
                            restaurantReference.trim()
                                    .toLowerCase(Locale.ROOT)
                    );
                }

                // Display the dish and its restaurant information.
                addDishCard(
                        dishID,
                        dishName,
                        ingredients,
                        price,
                        restaurantReference,
                        restaurant,
                        dishImageUri
                );
            }
        } finally {
            cursor.close();
        }

        if (menuContainer.getChildCount() == 0) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText(
                    "No food or dishes are currently available."
            );
            emptyMessage.setTextSize(16);
            emptyMessage.setPadding(12, 20, 12, 20);

            menuContainer.addView(emptyMessage);
        }
    }

    // Create a menu card for each available dish.
    private void addDishCard(
            String dishID,
            String dishName,
            String ingredients,
            double price,
            String restaurantReference,
            RestaurantInfo restaurant,
            String dishImageUri) {

        // Main card.
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                dpToPx(12),
                dpToPx(12),
                dpToPx(12),
                dpToPx(12)
        );

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dpToPx(14));
        cardBackground.setStroke(dpToPx(1), Color.rgb(225, 225, 225));

        card.setBackground(cardBackground);
        card.setElevation(dpToPx(2));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                dpToPx(8),
                dpToPx(6),
                dpToPx(8),
                dpToPx(10)
        );

        card.setLayoutParams(cardParams);

        // Horizontal row containing the dish image and information.
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.HORIZONTAL);
        mainLayout.setGravity(Gravity.CENTER_VERTICAL);

        // Dish image.
        ImageView dishImage = new ImageView(this);

        LinearLayout.LayoutParams dishImageParams =
                new LinearLayout.LayoutParams(
                        dpToPx(115),
                        dpToPx(115)
                );

        dishImageParams.setMargins(0, 0, dpToPx(12), 0);

        dishImage.setLayoutParams(dishImageParams);
        dishImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        dishImage.setPadding(
                dpToPx(4),
                dpToPx(4),
                dpToPx(4),
                dpToPx(4)
        );

        GradientDrawable imageBackground = new GradientDrawable();
        imageBackground.setColor(Color.rgb(247, 247, 247));
        imageBackground.setCornerRadius(dpToPx(10));
        dishImage.setBackground(imageBackground);
        dishImage.setClipToOutline(true);

        // Load the food/dish image using Glide.
        Glide.with(this)
                .load(dishImageUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(dishImage);

        mainLayout.addView(dishImage);

        // Dish information container.
        LinearLayout informationLayout = new LinearLayout(this);
        informationLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams informationParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        informationLayout.setLayoutParams(informationParams);

        // Dish name.
        TextView nameText = new TextView(this);
        nameText.setText(dishName);
        nameText.setTextSize(17);
        nameText.setTextColor(Color.rgb(45, 45, 45));
        nameText.setTypeface(null, Typeface.BOLD);
        nameText.setMaxLines(2);

        informationLayout.addView(nameText);

        // Main ingredients.
        TextView ingredientsText = new TextView(this);
        ingredientsText.setText("Main ingredients: " + ingredients);
        ingredientsText.setTextSize(12);
        ingredientsText.setTextColor(Color.rgb(115, 115, 115));
        ingredientsText.setPadding(0, dpToPx(3), 0, dpToPx(3));
        ingredientsText.setMaxLines(2);

        informationLayout.addView(ingredientsText);

        // Price.
        TextView priceText = new TextView(this);
        priceText.setText(
                String.format(
                        Locale.getDefault(),
                        "$%.2f",
                        price
                )
        );

        priceText.setTextSize(16);
        priceText.setTextColor(Color.rgb(45, 45, 45));
        priceText.setTypeface(null, Typeface.BOLD);
        priceText.setPadding(0, dpToPx(2), 0, dpToPx(5));

        informationLayout.addView(priceText);

        // Restaurant logo and name in the same row.
        LinearLayout restaurantRow = new LinearLayout(this);
        restaurantRow.setOrientation(LinearLayout.HORIZONTAL);
        restaurantRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView restaurantLogo = new ImageView(this);

        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(
                        dpToPx(52),
                        dpToPx(52)
                );

        logoParams.setMargins(0, 0, dpToPx(8), 0);

        restaurantLogo.setLayoutParams(logoParams);
        restaurantLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        GradientDrawable logoBackground = new GradientDrawable();
        logoBackground.setColor(Color.rgb(247, 247, 247));
        logoBackground.setCornerRadius(dpToPx(8));
        restaurantLogo.setBackground(logoBackground);

        // Load the restaurant logo using Glide.
        // Retrieve the restaurant image URI.
        String restaurantImageUri = null;
        String restaurantName = restaurantReference;

        if (restaurant != null) {
            restaurantImageUri = restaurant.imageUri;
            restaurantName = restaurant.name;
        }

        // Get the restaurant-specific fallback image.
                int fallbackImage = getRestaurantFallbackImage(restaurantName);

        // Load the restaurant logo using Glide.
                Glide.with(this)
                        .load(restaurantImageUri)
                        .placeholder(fallbackImage)
                        .error(fallbackImage)
                        .fallback(fallbackImage)
                        .fitCenter()
                        .into(restaurantLogo);

        restaurantRow.addView(restaurantLogo);

        TextView restaurantNameText = new TextView(this);

        restaurantNameText.setText(
                restaurant != null
                        ? restaurant.name
                        : (restaurantReference == null
                        ? "Unknown restaurant"
                        : restaurantReference)
        );

        restaurantNameText.setTextSize(13);
        restaurantNameText.setTextColor(Color.rgb(65, 65, 65));
        restaurantNameText.setTypeface(null, Typeface.BOLD);
        restaurantNameText.setMaxLines(2);

        restaurantRow.addView(restaurantNameText);

        informationLayout.addView(restaurantRow);

        // Additional restaurant information.
        if (restaurant != null) {

            TextView restaurantDetails = new TextView(this);

            restaurantDetails.setText(
                    restaurant.style + " • " +
                            restaurant.location + "\n" +
                            String.format(
                                    Locale.getDefault(),
                                    "Minimum order: $%.2f",
                                    restaurant.minimumCharge
                            )
            );

            restaurantDetails.setTextSize(10);
            restaurantDetails.setTextColor(Color.rgb(130, 130, 130));
            restaurantDetails.setPadding(0, dpToPx(3), 0, 0);
            restaurantDetails.setMaxLines(2);

            informationLayout.addView(restaurantDetails);
        }

        mainLayout.addView(informationLayout);

        card.addView(mainLayout);

        // Divider between dish information and quantity controls.
        View divider = new View(this);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(1)
                );

        dividerParams.setMargins(
                0,
                dpToPx(12),
                0,
                dpToPx(10)
        );

        divider.setLayoutParams(dividerParams);
        divider.setBackgroundColor(Color.rgb(235, 235, 235));

        card.addView(divider);

        // Quantity controls.
        LinearLayout quantityLayout = new LinearLayout(this);
        quantityLayout.setOrientation(LinearLayout.HORIZONTAL);
        quantityLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView quantityText = new TextView(this);
        quantityText.setText("Quantity: 0");
        quantityText.setTextSize(13);
        quantityText.setTextColor(Color.rgb(75, 75, 75));

        // Add button.
        Button addButton = new Button(this);
        addButton.setText("ADD");
        addButton.setTextSize(12);
        addButton.setAllCaps(false);
        addButton.setTextColor(Color.WHITE);
        addButton.setMinHeight(dpToPx(42));
        addButton.setMinimumHeight(dpToPx(42));
        addButton.setPadding(
                dpToPx(12), 0, dpToPx(12), 0
        );

        addButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(111, 78, 170)
                )
        );

        LinearLayout.LayoutParams addParams =
                new LinearLayout.LayoutParams(
                        dpToPx(90),
                        dpToPx(44)
                );

        addParams.setMargins(0, 0, dpToPx(6), 0);
        addButton.setLayoutParams(addParams);

        // Remove button.
        Button removeButton = new Button(this);
        removeButton.setText("-");
        removeButton.setTextSize(16);
        removeButton.setAllCaps(false);
        removeButton.setMinHeight(dpToPx(42));
        removeButton.setMinimumHeight(dpToPx(42));

        LinearLayout.LayoutParams removeParams =
                new LinearLayout.LayoutParams(
                        dpToPx(55),
                        dpToPx(44)
                );

        removeParams.setMargins(0, 0, dpToPx(10), 0);
        removeButton.setLayoutParams(removeParams);

        // Add dish to cart.
        addButton.setOnClickListener(v -> {

            CartItem item = cart.get(dishID);

            if (item == null) {

                item = new CartItem(
                        dishID,
                        dishName,
                        restaurant == null
                                ? restaurantReference
                                : restaurant.name,
                        price,
                        dishImageUri
                );

                cart.put(dishID, item);
            }

            item.quantity++;

            quantityText.setText(
                    "Quantity: " + item.quantity
            );

            updateCartSummary();
        });

        // Remove dish from cart.
        removeButton.setOnClickListener(v -> {

            CartItem item = cart.get(dishID);

            if (item != null && item.quantity > 0) {

                item.quantity--;

                if (item.quantity == 0) {
                    cart.remove(dishID);
                }

                quantityText.setText(
                        "Quantity: " + item.quantity
                );

                updateCartSummary();
            }
        });

        quantityLayout.addView(addButton);
        quantityLayout.addView(removeButton);

        LinearLayout.LayoutParams quantityTextParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        quantityText.setLayoutParams(quantityTextParams);

        quantityLayout.addView(quantityText);

        card.addView(quantityLayout);

        // Add completed card to the menu.
        menuContainer.addView(card);
    }


    // Calculate the current cart total.
    private void updateCartSummary() {

        orderTotal = 0.0;
        totalItems = 0;

        for (CartItem item : cart.values()) {

            orderTotal += item.price * item.quantity;
            totalItems += item.quantity;
        }

        cartSummary.setText(
                String.format(
                        Locale.getDefault(),
                        "Your order: %d items | Total: $%.2f",
                        totalItems,
                        orderTotal
                )
        );
    }

    // Display the selected items before confirmation.
    private void reviewOrder() {

        if (cart.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please add at least one dish to your order.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Create the order summary container.
        LinearLayout orderLayout = new LinearLayout(this);
        orderLayout.setOrientation(LinearLayout.VERTICAL);
        orderLayout.setPadding(20, 10, 20, 10);

        // Allow scrolling when multiple dishes are selected.
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(orderLayout);

        for (CartItem item : cart.values()) {

            LinearLayout dishLayout = new LinearLayout(this);
            dishLayout.setOrientation(LinearLayout.VERTICAL);
            dishLayout.setPadding(0, 12, 0, 16);

            // Display ONLY the food/dish image.
            if (item.dishImageUri != null &&
                    !item.dishImageUri.isEmpty()) {

                ImageView dishImage = new ImageView(this);

                LinearLayout.LayoutParams imageParams =
                        new LinearLayout.LayoutParams(
                                dpToPx(120),
                                dpToPx(120)
                        );

                imageParams.setMargins(0, 0, 0, 10);

                dishImage.setLayoutParams(imageParams);
                dishImage.setScaleType(ImageView.ScaleType.FIT_CENTER);

                // Load the dish image in the order review.
                Glide.with(this)
                        .load(item.dishImageUri)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .centerCrop()
                        .into(dishImage);

                dishLayout.addView(dishImage);
            }

            // Dish name.
            TextView nameText = new TextView(this);
            nameText.setText(item.dishName);
            nameText.setTextSize(18);
            nameText.setTypeface(null, Typeface.BOLD);

            dishLayout.addView(nameText);

            // Restaurant name (text only).
            TextView restaurantText = new TextView(this);
            restaurantText.setText(
                    "Restaurant: " + item.restaurantName
            );
            restaurantText.setTextSize(14);

            dishLayout.addView(restaurantText);

            // Quantity.
            TextView quantityText = new TextView(this);
            quantityText.setText(
                    "Quantity: " + item.quantity
            );
            quantityText.setTextSize(14);

            dishLayout.addView(quantityText);

            // Subtotal.
            TextView subtotalText = new TextView(this);
            subtotalText.setText(
                    String.format(
                            Locale.getDefault(),
                            "Subtotal: $%.2f",
                            item.price * item.quantity
                    )
            );
            subtotalText.setTextSize(15);
            subtotalText.setTypeface(null, Typeface.BOLD);

            dishLayout.addView(subtotalText);

            // Add divider between dishes.
            View divider = new View(this);
            divider.setBackgroundColor(Color.LTGRAY);

            LinearLayout.LayoutParams dividerParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            2
                    );

            dividerParams.setMargins(0, 12, 0, 0);
            divider.setLayoutParams(dividerParams);

            dishLayout.addView(divider);

            orderLayout.addView(dishLayout);
        }

        // Display total.
        TextView totalText = new TextView(this);

        totalText.setText(
                String.format(
                        Locale.getDefault(),
                        "Total: $%.2f",
                        orderTotal
                )
        );

        totalText.setTextSize(20);
        totalText.setTypeface(null, Typeface.BOLD);
        totalText.setPadding(0, 16, 0, 10);

        orderLayout.addView(totalText);

        // Display the order summary.
        new AlertDialog.Builder(this)
                .setTitle("Order Summary")
                .setView(scrollView)
                .setPositiveButton("Confirm", (dialog, which) -> {

                    StringBuilder orderDetails = new StringBuilder();

                    for (CartItem item : cart.values()) {
                        if (orderDetails.length() > 0) {
                            orderDetails.append(", ");
                        }

                        orderDetails.append(item.dishName)
                                .append(" x")
                                .append(item.quantity);
                    }

                    String orderDate = new SimpleDateFormat(
                            "dd/MM/yyyy HH:mm",
                            Locale.getDefault()
                    ).format(new Date());

                    long savedOrder = restaurantDatabase.saveCustomerOrder(
                            "customer",
                            orderDate,
                            orderDetails.toString(),
                            orderTotal
                    );

                    if (savedOrder != -1) {
                        Toast.makeText(
                                this,
                                "Order confirmed and saved.",
                                Toast.LENGTH_LONG
                        ).show();

                        cart.clear();
                        updateCartSummary();
                        recreate();
                    } else {
                        Toast.makeText(
                                this,
                                "There was a problem saving your order.",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                })
                .setNegativeButton("Go Back", null)
                .show();
    }

    // Restaurant information model.
    // Restaurant information model.
    private static class RestaurantInfo {

        String id;
        String name;
        String style;
        String location;
        double minimumCharge;
        String imageUri;

        RestaurantInfo(
                String id,
                String name,
                String style,
                String location,
                double minimumCharge,
                String imageUri) {

            this.id = id;
            this.name = name;
            this.style = style;
            this.location = location;
            this.minimumCharge = minimumCharge;
            this.imageUri = imageUri;
        }
    }

    // Selected dish information model.
    private static class CartItem {

        String dishID;
        String dishName;
        String restaurantName;
        String dishImageUri;

        double price;
        int quantity;

        CartItem(
                String dishID,
                String dishName,
                String restaurantName,
                double price,
                String dishImageUri) {

            this.dishID = dishID;
            this.dishName = dishName;
            this.restaurantName = restaurantName;
            this.price = price;
            this.dishImageUri = dishImageUri;
            this.quantity = 0;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.order, menu);

        return true;
    }

    @Override
    protected void onDestroy() {

        if (foodDatabase != null) {
            foodDatabase.close();
        }

        if (restaurantDatabase != null) {
            restaurantDatabase.close();
        }

        super.onDestroy();
    }
}
