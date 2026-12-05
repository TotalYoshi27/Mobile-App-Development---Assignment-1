package com.example.assignment1;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.bumptech.glide.Glide;

public class PastOrdersActivity extends AppCompatActivity {

    private RestaurantDataBaseManager databaseManager;
    private LinearLayout ordersContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_past_orders);

        ordersContainer = findViewById(R.id.ordersContainer);
        Button backButton = findViewById(R.id.backToCustomerMenu);
        backButton.setOnClickListener(v -> finish());

        databaseManager = new RestaurantDataBaseManager(this);
        displayOrders();
    }

    // Retrieve and display the logged-in customer's previous orders.
    private void displayOrders() {
        ArrayList<String> orders = databaseManager.retrieveCustomerOrders("customer");

        if (orders.isEmpty()) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("You haven't placed any orders yet.");
            emptyMessage.setTextSize(17);
            emptyMessage.setTextColor(Color.DKGRAY);
            emptyMessage.setPadding(dpToPx(16), dpToPx(24), dpToPx(16), dpToPx(24));
            ordersContainer.addView(emptyMessage);
            return;
        }

        for (String order : orders) {
            addOrderCard(order);
        }
    }

    // Display each order in its own clearly separated card.
    private void addOrderCard(String order) {
        String[] details = order.split("\\n", -1);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dpToPx(12));
        cardBackground.setStroke(dpToPx(1), Color.rgb(225, 225, 225));
        card.setBackground(cardBackground);
        card.setElevation(dpToPx(2));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dpToPx(14));
        card.setLayoutParams(cardParams);

        TextView orderNumber = new TextView(this);
        orderNumber.setText(details.length > 0 ? details[0] : "Order");
        orderNumber.setTextSize(19);
        orderNumber.setTextColor(Color.rgb(45, 35, 70));
        orderNumber.setTypeface(null, Typeface.BOLD);
        card.addView(orderNumber);

        if (details.length > 1) {
            addDetail(card, details[1], 14, false);
        }

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(230, 230, 230));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1));
        dividerParams.setMargins(0, dpToPx(10), 0, dpToPx(10));
        card.addView(divider, dividerParams);

        // Parse each saved dish and show its image and associated restaurant logo.
        String itemsLine = details.length > 2 ? details[2] : "Items: ";
        String items = itemsLine.startsWith("Items: ") ? itemsLine.substring(7) : itemsLine;
        addOrderItems(card, items);

        if (details.length > 3) {
            TextView total = new TextView(this);
            total.setText(details[3]);
            total.setTextSize(17);
            total.setTextColor(Color.rgb(45, 35, 70));
            total.setTypeface(null, Typeface.BOLD);
            total.setPadding(0, dpToPx(12), 0, 0);
            card.addView(total);
        }

        ordersContainer.addView(card);
    }

    private void addOrderItems(LinearLayout card, String items) {
        if (items == null || items.trim().isEmpty()) {
            addDetail(card, "No item details available", 15, false);
            return;
        }

        // Existing orders are saved as "Dish Name x1, Another Dish x2".
        String[] savedItems = items.split(",\\s*");
        // A simpler per-item pattern also supports dish names containing spaces.
        Pattern itemPattern = Pattern.compile("(.+?)\\s+x(\\d+)", Pattern.CASE_INSENSITIVE);
        for (String savedItem : savedItems) {
            Matcher matcher = itemPattern.matcher(savedItem.trim());
            if (matcher.matches()) {
                String dishName = matcher.group(1).trim();
                String quantity = matcher.group(2);
                addDishRow(card, dishName, quantity);
            } else {
                addDetail(card, savedItem.trim(), 15, false);
            }
        }
    }

    private void addDishRow(LinearLayout card, String dishName, String quantity) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(0, dpToPx(6), 0, dpToPx(6));

        ImageView dishImage = new ImageView(this);
        LinearLayout.LayoutParams dishImageParams = new LinearLayout.LayoutParams(dpToPx(76), dpToPx(76));
        dishImageParams.setMargins(0, 0, dpToPx(12), 0);
        dishImage.setLayoutParams(dishImageParams);
        dishImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        dishImage.setBackground(makeImageBackground());
        dishImage.setClipToOutline(true);
        loadDishImage(dishImage, dishName);
        row.addView(dishImage);

        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView name = new TextView(this);
        name.setText(dishName);
        name.setTextSize(16);
        name.setTextColor(Color.rgb(45, 45, 45));
        name.setTypeface(null, Typeface.BOLD);
        textColumn.addView(name);

        TextView quantityText = new TextView(this);
        quantityText.setText("Quantity: " + quantity);
        quantityText.setTextSize(14);
        quantityText.setTextColor(Color.DKGRAY);
        quantityText.setPadding(0, dpToPx(3), 0, 0);
        textColumn.addView(quantityText);
        row.addView(textColumn);

        ImageView restaurantLogo = new ImageView(this);
        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(
                    dpToPx(64),
                    dpToPx(64)
                );
        logoParams.setMargins(dpToPx(8), 0, 0, 0);
        restaurantLogo.setLayoutParams(logoParams);
        restaurantLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        restaurantLogo.setBackground(makeImageBackground());
        restaurantLogo.setPadding(dpToPx(3), dpToPx(3), dpToPx(3), dpToPx(3));
        loadRestaurantLogo(restaurantLogo, dishName);
        row.addView(restaurantLogo);

        card.addView(row);
    }
    private void loadDishImage(ImageView imageView, String dishName) {

        Cursor cursor = databaseManager.getDishAndRestaurantImages(dishName);
        String imageUri = null;

        try {
            if (cursor != null && cursor.moveToFirst()) {
                imageUri = cursor.getString(
                        cursor.getColumnIndexOrThrow("dish_image_uri")
                );
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        // Set a suitable fallback image.
        int fallbackImage = android.R.drawable.ic_menu_gallery;

        String normalized = dishName.toLowerCase(Locale.ROOT);

        if (normalized.contains("krabby patty")) {
            fallbackImage = R.drawable.krabby_patty;
        } else if (normalized.contains("cucumber")
                || normalized.contains("tomato")) {
            fallbackImage = R.drawable.cucumber_tomato_salad;
        }

        // Load the image from its saved URI or website URL.
        Glide.with(this)
                .load(imageUri)
                .placeholder(fallbackImage)
                .error(fallbackImage)
                .centerCrop()
                .into(imageView);
    }
    private void loadRestaurantLogo(ImageView imageView, String dishName) {

        Cursor cursor = databaseManager.getDishAndRestaurantImages(dishName);

        String imageUri = null;
        String restaurantName = "";

        try {
            if (cursor != null && cursor.moveToFirst()) {

                imageUri = cursor.getString(
                        cursor.getColumnIndexOrThrow("restaurant_image_uri")
                );

                restaurantName = cursor.getString(
                        cursor.getColumnIndexOrThrow("restaurant_name")
                );
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        // Choose a fallback logo.
        int fallbackImage = android.R.drawable.ic_menu_gallery;

        String normalized = restaurantName == null
                ? ""
                : restaurantName.toLowerCase(Locale.ROOT);

        if (normalized.contains("krusty") || normalized.contains("krab")) {
            fallbackImage = R.drawable.krusty_krab_logo;

        } else if (normalized.contains("woolworth")
                || normalized.contains("woolies")) {
            fallbackImage = R.drawable.woolies_logo;

        } else if (normalized.contains("thai paragon")) {
            fallbackImage = R.drawable.thai_paragon_logo;
        }

        // Load the actual restaurant logo.
        Glide.with(this)
                .load(imageUri)
                .placeholder(fallbackImage)
                .error(fallbackImage)
                .fitCenter()
                .into(imageView);
    }

    private GradientDrawable makeImageBackground() {
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(245, 245, 245));
        background.setCornerRadius(dpToPx(8));
        background.setStroke(dpToPx(1), Color.rgb(225, 225, 225));
        return background;
    }

    private void addDetail(LinearLayout parent, String value, int textSize, boolean bold) {
        TextView detail = new TextView(this);
        detail.setText(value);
        detail.setTextSize(textSize);
        detail.setTextColor(Color.rgb(65, 65, 65));
        if (bold) detail.setTypeface(null, Typeface.BOLD);
        detail.setPadding(0, dpToPx(4), 0, dpToPx(4));
        parent.addView(detail);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        if (databaseManager != null) databaseManager.close();
        super.onDestroy();
    }
}
