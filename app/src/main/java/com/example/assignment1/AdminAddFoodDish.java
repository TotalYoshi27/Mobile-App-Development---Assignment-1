
package com.example.assignment1;

import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AdminAddFoodDish#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AdminAddFoodDish extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    // Declare variables
    private FoodDishDatabaseManager mydManager1;
    private TextView response;
    private EditText id, name, resName, ingred, price;
    private Button addButton, backButton;
    private Button selectImageButton;
    private ImageView foodDishImage;

    // To store the selected food/dish image
    private Uri selectedImageUri;

    // To select an image from the device
    private ActivityResultLauncher<String[]> imagePicker;

    public AdminAddFoodDish() {
        // Required empty public constructor
    }

    public static AdminAddFoodDish newInstance(String param1, String param2) {
        AdminAddFoodDish fragment = new AdminAddFoodDish();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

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

        View addViewFoodDish = inflater.inflate(
                R.layout.fragment_admin_add_food_dish,
                container,
                false
        );

        // Declare database and form variables
        mydManager1 = new FoodDishDatabaseManager(getActivity());

        // Link variables with UI controls
        response = addViewFoodDish.findViewById(R.id.response);

        id = addViewFoodDish.findViewById(R.id.food_dish_ID_txt);
        // Automatically generate the next available Food/Dish ID.
        id.setText(mydManager1.getNextFoodDishID());
        // Prevent the administrator from manually changing the ID.
        id.setFocusable(false);
        id.setFocusableInTouchMode(false);
        id.setCursorVisible(false);
        id.setClickable(false);

        name = addViewFoodDish.findViewById(R.id.food_dish_name_txt);
        resName = addViewFoodDish.findViewById(R.id.restaurant_txt);
        ingred = addViewFoodDish.findViewById(R.id.ingredients_txt);
        price = addViewFoodDish.findViewById(R.id.price_txt);

        addButton = addViewFoodDish.findViewById(R.id.add_dish_button);
        selectImageButton = addViewFoodDish.findViewById(R.id.select_food_dish_image_button);
        foodDishImage = addViewFoodDish.findViewById(R.id.food_dish_image);

        // Hide the response message area
        response.setVisibility(View.GONE);

        // To select a food/dish image
        selectImageButton.setOnClickListener(v -> {
            imagePicker.launch(new String[]{"image/*"});
        });

        addButton.setOnClickListener(v -> {

            // Check that the required fields have been entered
            if (id.getText().toString().trim().isEmpty()
                    || name.getText().toString().trim().isEmpty()
                    || resName.getText().toString().trim().isEmpty()
                    || ingred.getText().toString().trim().isEmpty()
                    || price.getText().toString().trim().isEmpty()) {

                Toast.makeText(
                        getContext(),
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            try {
                double dishPrice = Double.parseDouble(
                        price.getText().toString().trim()
                );

                if (dishPrice < 0) {
                    Toast.makeText(
                            getContext(),
                            "Price cannot be negative",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                // Insert input taken from the form into the database
                boolean recInserted = mydManager1.addRowFoodDish(
                        id.getText().toString().trim(),
                        name.getText().toString().trim(),
                        resName.getText().toString().trim(),
                        ingred.getText().toString().trim(),
                        dishPrice,
                        selectedImageUri != null
                                ? selectedImageUri.toString()
                                : null
                );

                if (recInserted) {

                    Toast.makeText(
                            getContext(),
                            "Food/Dish added successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Clear the form and generate the next available ID.
                    id.setText(mydManager1.getNextFoodDishID());
                    name.setText("");
                    resName.setText("");
                    ingred.setText("");
                    price.setText("");

                    // Clear the selected image
                    selectedImageUri = null;
                    foodDishImage.setImageResource(
                            android.R.drawable.ic_menu_gallery
                    );

                } else {

                    Toast.makeText(
                            getContext(),
                            "Food/Dish could not be added",
                            Toast.LENGTH_SHORT
                    ).show();
                }

            } catch (NumberFormatException e) {

                Toast.makeText(
                        getContext(),
                        "Please enter a valid price",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // Link the Back button to the UI
        backButton = addViewFoodDish.findViewById(R.id.back_to_food_dish_button);

        // Return to the Restaurant Screen when the Back button is clicked
        backButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        return addViewFoodDish;
    }
}
