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

public class AdminAddRestaurant extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // Declare variables
    private RestaurantDatabaseManager mydManager;
    private TextView response;
    private EditText id, n, sf, loc, moc;
    private Button addButton, backButton;

    // Variables for restaurant image
    private ImageView restaurantImage;
    private Button selectRestaurantImageButton;
    private Uri selectedImageUri;
    private ActivityResultLauncher<String[]> imagePicker;

    private String mParam1;
    private String mParam2;

    public AdminAddRestaurant() {
        // Required empty public constructor
    }

    public static AdminAddRestaurant newInstance(String param1, String param2) {
        AdminAddRestaurant fragment = new AdminAddRestaurant();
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

        // Open the device file picker to select a restaurant logo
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
                        } catch (SecurityException e) {
                            // The image can still be displayed during this session
                        }

                        restaurantImage.setImageURI(selectedImageUri);

                        Toast.makeText(
                                getContext(),
                                "Restaurant logo selected",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View addView = inflater.inflate(
                R.layout.fragment_admin_add_restaurant,
                container,
                false
        );

        // Declare database and form variables
        mydManager = new RestaurantDatabaseManager(getActivity());

        // Link variables with UI controls
        response = addView.findViewById(R.id.response);
        response.setVisibility(View.GONE);

        id = addView.findViewById(R.id.restaurant_ID_txt);
        // Automatically generate the next available Restaurant ID.
        id.setText(mydManager.getNextRestaurantID());
        // Prevent the administrator from manually changing the ID.
        id.setFocusable(false);
        id.setFocusableInTouchMode(false);
        id.setCursorVisible(false);
        id.setClickable(false);

        n = addView.findViewById(R.id.restaurant_name_txt);
        sf = addView.findViewById(R.id.food_style_txt);
        loc = addView.findViewById(R.id.location_txt);
        moc = addView.findViewById(R.id.min_order_charge_txt);

        // Link restaurant image controls
        restaurantImage = addView.findViewById(R.id.restaurant_image);
        selectRestaurantImageButton =
                addView.findViewById(R.id.select_restaurant_image_button);

        selectRestaurantImageButton.setOnClickListener(v -> {
            imagePicker.launch(new String[]{"image/*"});
        });

        addButton = addView.findViewById(R.id.add_button);

        addButton.setOnClickListener(v -> {

            // Check that all required fields have been entered
            if (id.getText().toString().trim().isEmpty()
                    || n.getText().toString().trim().isEmpty()
                    || sf.getText().toString().trim().isEmpty()
                    || loc.getText().toString().trim().isEmpty()
                    || moc.getText().toString().trim().isEmpty()) {

                Toast.makeText(
                        getContext(),
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Check that the minimum order charge is a valid number
            double minOrderCharge;

            try {
                minOrderCharge = Double.parseDouble(
                        moc.getText().toString().trim()
                );

                if (minOrderCharge < 0) {
                    Toast.makeText(
                            getContext(),
                            "Minimum order charge cannot be negative",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

            } catch (NumberFormatException e) {

                Toast.makeText(
                        getContext(),
                        "Please enter a valid minimum order charge",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Insert input taken from the form into the database
            boolean recInserted = mydManager.addRow(
                    id.getText().toString().trim(),
                    n.getText().toString().trim(),
                    sf.getText().toString().trim(),
                    loc.getText().toString().trim(),
                    minOrderCharge,
                    selectedImageUri != null
                            ? selectedImageUri.toString()
                            : null
            );

            if (recInserted) {

                Toast.makeText(
                        getContext(),
                        "Restaurant added successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                // Clear the form and generate the next available ID.
                id.setText(mydManager.getNextRestaurantID());
                n.setText("");
                sf.setText("");
                loc.setText("");
                moc.setText("");

                // Clear the selected image
                selectedImageUri = null;
                restaurantImage.setImageResource(
                        android.R.drawable.ic_menu_gallery
                );

            } else {

                Toast.makeText(
                        getContext(),
                        "Restaurant could not be added",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // Link the Back button to the UI
        backButton = addView.findViewById(R.id.back_to_restaurant_button);

        // Return to the Restaurant Screen when the Back button is clicked
        backButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        return addView;
    }
}
