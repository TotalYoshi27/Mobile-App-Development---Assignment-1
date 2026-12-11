package com.example.assignment1;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

public class AdminEditFoodDish extends Fragment {

    // Declare Variables
    private FoodDishDatabaseManager FoodDishDatabase;
    private TextView response;
    private EditText id, dn, res, ingredients, price;
    private Button edit, delete, backButton;
    private Button selectImageButton;
    private ImageView foodDishImage;

    // To store the existing and selected Food/Dish image
    private String existingImageUri;
    private Uri selectedImageUri;

    // To select an image from the device from launcher
    private ActivityResultLauncher<String[]> imagePicker;

    // switch that makes the food/dish active (visible to customers) or inactive
    private androidx.appcompat.widget.SwitchCompat activeSwitch;

    // Runs when fragment is created
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // To open the device image picker to select a food/dish image
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    // continue only if the user actually picked an image (not cancelled)
                    if (uri != null) {
                        selectedImageUri = uri;
                        // remember the chosen image so it can be saved with the record
                        try {
                            // ask Android to keep read access to this image so it can shown later
                            requireContext().getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );
                        } catch (Exception e) {
                            // The image can still be displayed during this session
                            e.printStackTrace();
                        }

                        // show a preview of the chosen image
                        foodDishImage.setImageURI(selectedImageUri);

                        Toast.makeText(
                                getContext(),
                                "Food/Dish image selected",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    // Builds the edit form, loads the selected food/dish and connects the buttons.
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // load the edit-food/dish form layout
        View editView = inflater.inflate(
                R.layout.fragment_admin_edit_food_dish,
                container,
                false
        );

        // link variables with UI controls
        backButton = editView.findViewById(R.id.back_to_select_button);

        // the Back button returns to the selection screen
        backButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        response = editView.findViewById(R.id.response);

        // hide the response message area
        response.setVisibility(View.GONE);

        // link the ID, name, restaurant, ingredients and price fields
        id = editView.findViewById(R.id.food_dish_ID_txt);
        dn = editView.findViewById(R.id.dish_name_txt);
        res = editView.findViewById(R.id.restaurant_txt);
        ingredients = editView.findViewById(R.id.main_ingredients_txt);
        price = editView.findViewById(R.id.price_txt);

        // link the Confirm Edit and Delete buttons
        edit = editView.findViewById(R.id.confirm_edit_food_dish_button);
        delete = editView.findViewById(R.id.delete_food_dish_button);

        // link the select-image button and the image preview
        selectImageButton = editView.findViewById(R.id.select_food_dish_image_button);
        foodDishImage = editView.findViewById(R.id.food_dish_image);

        FoodDishDatabase = new FoodDishDatabaseManager(requireContext());

        // to select a new Food/Dish image
        selectImageButton.setOnClickListener(v -> {
            imagePicker.launch(new String[]{"image/*"});
        });

        // link the active switch and update its text whenever it is flicked on or off
        activeSwitch = editView.findViewById(R.id.active_switch);
        activeSwitch.setOnCheckedChangeListener((button, isChecked) -> updateActiveText(isChecked));

        // retrieve Bundle from SelectEditFoodDish containing Food/Dish ID
        Bundle bundle = getArguments();

        if (bundle != null) {

            String passedFoodDishID = bundle.getString("FoodDishID");

            if (passedFoodDishID != null) {
                // fill the form with this food/dish's saved details.
                LoadFoodDishInfo(passedFoodDishID);
            } else {
                Toast.makeText(
                        getContext(),
                        "Food/Dish ID was not provided",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {
            Toast.makeText(
                    getContext(),
                    "Food/Dish record was not selected",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // update Food/Dish record when the Edit button is clicked
        edit.setOnClickListener(v -> {
            updateFoodDishInfo();
        });

        // delete Food/Dish record when the Delete button is clicked
        delete.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Food/Dish")
                    .setMessage("Are you sure you want to delete this Food/Dish record?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        deleteFoodDish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        return editView; // Return the updated edit-food/dish screen view to be displayed
    }

    // Show whether the food/dish is active or inactive next to the switch
    private void updateActiveText(boolean isActive) {
        activeSwitch.setText(isActive ? "Food/Dish is active" : "Food/Dish is inactive");
    }

    // Choose a bundled fallback image based on keywords in the dish name
    private int getFoodDishFallbackImage(String dishName) {

        if (dishName == null) {
            return android.R.drawable.ic_menu_gallery;
        }

        String normalized = dishName.toLowerCase(java.util.Locale.ROOT);

        if (normalized.contains("krabby patty")) {
            return R.drawable.krabby_patty;
        } else if (normalized.contains("cucumber and tomato salad")) {
            return R.drawable.cucumber_tomato_salad;
        } else if (normalized.contains("chilli basil fried rice")) {
            return R.drawable.chilli_basil_fried_rice;
        } else if (normalized.contains("chicken and tomato pasta")) {
            return R.drawable.chicken_tomato_pasta;
        }

        return android.R.drawable.ic_menu_gallery;
    }

    // Loading Food/Dish information
    private void LoadFoodDishInfo(String foodDishID) {

        // look up the food/dish row by its ID
        Cursor cursor = FoodDishDatabase.getFoodDishByID(foodDishID);

        if (cursor != null && cursor.moveToFirst()) {

            // Copy each column of the row into the matching form field.
            id.setText(cursor.getString(cursor.getColumnIndexOrThrow("food_dish_ID")));
            dn.setText(cursor.getString(cursor.getColumnIndexOrThrow("dish_name")));
            res.setText(cursor.getString(cursor.getColumnIndexOrThrow("restaurant")));
            ingredients.setText(cursor.getString(cursor.getColumnIndexOrThrow("main_ingredients")));
            price.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow("price"))));

            // set the switch from the saved value (a NULL value counts as active)
            int activeIndex = cursor.getColumnIndexOrThrow("is_active");
            boolean isActive = cursor.isNull(activeIndex) || cursor.getInt(activeIndex) == 1;
            activeSwitch.setChecked(isActive);
            updateActiveText(isActive); // set the text now, because the listener does not fire if the value did not change

            /*
                Retrieve the existing restaurant image URI
                Find the image_uri column (-1 means it does not exist).
             */
            int imageColumnIndex = cursor.getColumnIndex("image_uri");

            if (imageColumnIndex != -1) {
                // remember the saved image so it is kept unless a new one is chosen
                existingImageUri = cursor.getString(imageColumnIndex);

                // show the saved image, or a placeholder icon if there is none.
                int fallbackImage = getFoodDishFallbackImage(cursor.getString(1));

                Glide.with(this)
                        .load(existingImageUri)
                        .placeholder(fallbackImage)
                        .error(fallbackImage)
                        .fallback(fallbackImage)
                        .fitCenter()
                        .into(foodDishImage);
            }

            cursor.close();

        } else {

            Toast.makeText(
                    getContext(),
                    "Food/Dish record could not be found",
                    Toast.LENGTH_SHORT
            ).show();

            if (cursor != null) {
                cursor.close();
            }
        }

        // prevent the primary key from being changed
        id.setEnabled(false);
    }

    // Updating Food/Dish records
    private void updateFoodDishInfo() {

        // read the current values from the form
        String foodDishID = id.getText().toString().trim();
        String dishName = dn.getText().toString().trim();
        String restaurant = res.getText().toString().trim();
        String mainIngredients = ingredients.getText().toString().trim();
        String priceText = price.getText().toString().trim();

        // make sure no field is empty
        if (foodDishID.isEmpty() || dishName.isEmpty()
                || restaurant.isEmpty() || mainIngredients.isEmpty()
                || priceText.isEmpty()) {

            Toast.makeText(
                    getContext(),
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
            ).show();
            return;  // Input failed: empty fields
        }

        double dishPrice;

        try {
            dishPrice = Double.parseDouble(priceText);
            if (dishPrice < 0) {
                Toast.makeText(
                        getContext(),
                        "Price cannot be negative",
                        Toast.LENGTH_SHORT
                ).show();
                return; // Input failed: charge cannot be negative
            }

        } catch (NumberFormatException e) {
            Toast.makeText(
                    getContext(),
                    "Please enter a valid price",
                    Toast.LENGTH_SHORT
            ).show();
            return; // Input failed: needs valid charge
        }

        /*
            Use the newly selected image if one was chosen.
            Otherwise, keep the existing food/dish image.
        */
        String imageUri = selectedImageUri != null
                ? selectedImageUri.toString()
                : existingImageUri;

        // Save the changes; the result is how many rows were updated
        int rowsUpdated = FoodDishDatabase.updateFoodDishRows(
                foodDishID,
                dishName,
                restaurant,
                mainIngredients,
                dishPrice,
                imageUri
        );

        // Success: confirm and remember the new image as the saved one
        if (rowsUpdated > 0) {
            // save whether the food/dish is active or inactive
            FoodDishDatabase.setFoodDishActive(foodDishID, activeSwitch.isChecked());
            Toast.makeText(
                    getContext(),
                    "Food/Dish updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Update the existing image URI
            existingImageUri = imageUri;
            selectedImageUri = null;

        } else {
            // No rows changed: tell the user the update failed.
            Toast.makeText(
                    getContext(),
                    "Food/Dish could not be updated",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Deleting Food/Dish records
    private void deleteFoodDish() {

        // get the ID of the food/dish being edited
        String foodDishID = id.getText().toString().trim();

        // delete the matching row; the result is how many rows were removed
        int rowsDeleted = FoodDishDatabase.deleteFoodDish(foodDishID);

        // Success: confirm and go back to the previous screen
        if (rowsDeleted > 0) {
            Toast.makeText(
                    getContext(),
                    "Food/Dish deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Close this edit fragment and return to the previous selection screen
            requireActivity().getSupportFragmentManager().popBackStack();

        } else {
            // Nothing was deleted: tell the user.
            Toast.makeText(
                    getContext(),
                    "Food/Dish could not be deleted",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}