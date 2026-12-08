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

public class AdminEditFoodDish extends Fragment {

    private FoodDishDatabaseManager FoodDishDatabase;
    private TextView response;
    private EditText id, dn, res, ingredients, price;
    private Button edit, delete, backButton;
    private Button selectImageButton;
    private ImageView foodDishImage;

    // To store the existing and selected Food/Dish image
    private String existingImageUri;
    private Uri selectedImageUri;

    // To select an image from the device
    private ActivityResultLauncher<String[]> imagePicker;

    public AdminEditFoodDish() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // To open the device image picker
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;

                        try {
                            requireContext().getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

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

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View editView = inflater.inflate(
                R.layout.fragment_admin_edit_food_dish,
                container,
                false
        );

        // Link variables with UI controls
        backButton = editView.findViewById(R.id.back_to_select_button);

        backButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        response = editView.findViewById(R.id.response);

        // Hide the response message area
        response.setVisibility(View.GONE);

        id = editView.findViewById(R.id.food_dish_ID_txt);
        dn = editView.findViewById(R.id.dish_name_txt);
        res = editView.findViewById(R.id.restaurant_txt);
        ingredients = editView.findViewById(R.id.main_ingredients_txt);
        price = editView.findViewById(R.id.price_txt);

        edit = editView.findViewById(R.id.confirm_edit_food_dish_button);
        delete = editView.findViewById(R.id.delete_food_dish_button);

        selectImageButton =
                editView.findViewById(R.id.select_food_dish_image_button);

        foodDishImage = editView.findViewById(R.id.food_dish_image);

        FoodDishDatabase = new FoodDishDatabaseManager(requireContext());

        // To select a new Food/Dish image
        selectImageButton.setOnClickListener(v -> {
            imagePicker.launch(new String[]{"image/*"});
        });

        // Retrieve Bundle from SelectEditFoodDish containing Food/Dish ID
        Bundle bundle = getArguments();

        if (bundle != null) {

            String passedFoodDishID = bundle.getString("FoodDishID");

            if (passedFoodDishID != null) {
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

        // Update Food/Dish record when the Edit button is clicked
        edit.setOnClickListener(v -> {
            updateFoodDishInfo();
        });

        // Delete Food/Dish record when the Delete button is clicked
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

        return editView;
    }

    // To load Food/Dish information
    private void LoadFoodDishInfo(String foodDishID) {

        Cursor cursor = FoodDishDatabase.getFoodDishByID(foodDishID);

        if (cursor != null && cursor.moveToFirst()) {

            id.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("food_dish_ID")
            ));

            dn.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("dish_name")
            ));

            res.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("restaurant")
            ));

            ingredients.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("main_ingredients")
            ));

            price.setText(String.valueOf(
                    cursor.getDouble(
                            cursor.getColumnIndexOrThrow("price")
                    )
            ));

            // Retrieve the existing Food/Dish image
            existingImageUri = cursor.getString(
                    cursor.getColumnIndexOrThrow("image_uri")
            );

            if (existingImageUri != null && !existingImageUri.isEmpty()) {
                foodDishImage.setImageURI(Uri.parse(existingImageUri));
            } else {
                foodDishImage.setImageResource(
                        android.R.drawable.ic_menu_gallery
                );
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

        // Prevent the primary key from being changed
        id.setEnabled(false);
    }

    // To update Food/Dish records
    private void updateFoodDishInfo() {

        String foodDishID = id.getText().toString().trim();
        String dishName = dn.getText().toString().trim();
        String restaurant = res.getText().toString().trim();
        String mainIngredients = ingredients.getText().toString().trim();
        String priceText = price.getText().toString().trim();

        if (foodDishID.isEmpty() || dishName.isEmpty()
                || restaurant.isEmpty() || mainIngredients.isEmpty()
                || priceText.isEmpty()) {

            Toast.makeText(
                    getContext(),
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
            ).show();

            return;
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

                return;
            }

        } catch (NumberFormatException e) {

            Toast.makeText(
                    getContext(),
                    "Please enter a valid price",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Keep the existing image if a new image has not been selected
        String imageUri = selectedImageUri != null
                ? selectedImageUri.toString()
                : existingImageUri;

        int rowsUpdated = FoodDishDatabase.updateFoodDishRows(
                foodDishID,
                dishName,
                restaurant,
                mainIngredients,
                dishPrice,
                imageUri
        );

        if (rowsUpdated > 0) {

            Toast.makeText(
                    getContext(),
                    "Food/Dish updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Update the existing image URI
            existingImageUri = imageUri;
            selectedImageUri = null;

        } else {

            Toast.makeText(
                    getContext(),
                    "Food/Dish could not be updated",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // To delete Food/Dish records
    private void deleteFoodDish() {

        String foodDishID = id.getText().toString().trim();

        int rowsDeleted = FoodDishDatabase.deleteFoodDish(foodDishID);

        if (rowsDeleted > 0) {

            Toast.makeText(
                    getContext(),
                    "Food/Dish deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            requireActivity().getSupportFragmentManager().popBackStack();

        } else {

            Toast.makeText(
                    getContext(),
                    "Food/Dish could not be deleted",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
