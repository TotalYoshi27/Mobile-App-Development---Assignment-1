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

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // open the device file picker to select a restaurant logo
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    // continue only if the user actually picked an image (not cancelled)
                    if (uri != null) {
                        // remember the chosen image so it can be saved with the record
                        selectedImageUri = uri;

                        try {
                            // ask Android to keep read access to this image so it can still be shown later
                            requireContext().getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );
                        } catch (SecurityException e) {
                            // The image can still be displayed during this session
                        }

                        // show a preview of the chosen image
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

    // Builds the form and connects all of its buttons
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // load the add-restaurant form layout
        View addView = inflater.inflate(
                R.layout.fragment_admin_add_restaurant,
                container,
                false
        );

        // declare database and form variables
        mydManager = new RestaurantDatabaseManager(getActivity());

        // link variables with UI controls
        response = addView.findViewById(R.id.response);
        response.setVisibility(View.GONE);

        id = addView.findViewById(R.id.restaurant_ID_txt);
        // automatically generate the next available Restaurant ID
        id.setText(mydManager.getNextRestaurantID());
        // prevent the administrator from manually changing the ID
        id.setFocusable(false);
        id.setFocusableInTouchMode(false);
        id.setCursorVisible(false);
        id.setClickable(false);

        // link the name, food style, location and minimum order charge fields
        n = addView.findViewById(R.id.restaurant_name_txt);
        sf = addView.findViewById(R.id.food_style_txt);
        loc = addView.findViewById(R.id.location_txt);
        moc = addView.findViewById(R.id.min_order_charge_txt);

        // link restaurant image controls
        restaurantImage = addView.findViewById(R.id.restaurant_image);
        selectRestaurantImageButton =
                addView.findViewById(R.id.select_restaurant_image_button);

        // open the image picker when the select-image button is tapped
        selectRestaurantImageButton.setOnClickListener(v -> {
            imagePicker.launch(new String[]{"image/*"});
        });

        // link the Add button
        addButton = addView.findViewById(R.id.add_button);
        addButton.setOnClickListener(v -> { // validate the form, then save the restaurant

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

                return; // returns toast statement - empty fields
            }

            // check that the minimum order charge is a valid number
            double minOrderCharge;

            try {
                // convert the typed text into a number
                minOrderCharge = Double.parseDouble(
                        moc.getText().toString().trim()
                );

                // reject negative charges
                if (minOrderCharge < 0) {
                    Toast.makeText(
                            getContext(),
                            "Minimum order charge cannot be negative",
                            Toast.LENGTH_SHORT
                    ).show();

                    return; // returns toast statement - negative charge
                }

            } catch (NumberFormatException e) {
                // the text was not a valid number: tell the user and stop

                Toast.makeText(
                        getContext(),
                        "Please enter a valid minimum order charge",
                        Toast.LENGTH_SHORT
                ).show();

                return; // returns toast statement - invalid number
            }

            // Insert input taken from the form into the database
            boolean recInserted = mydManager.addRow(
                    id.getText().toString().trim(),
                    n.getText().toString().trim(),
                    sf.getText().toString().trim(),
                    loc.getText().toString().trim(),
                    minOrderCharge,

                    // Convert the selected image URI to a String if an image was chosen, otherwise set to null
                    selectedImageUri != null
                            ? selectedImageUri.toString()
                            : null
            );

            // Insert succeeded: confirm to the user and reset the form
            if (recInserted) {

                Toast.makeText(
                        getContext(),
                        "Restaurant added successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                // clear the form and generate the next available ID
                id.setText(mydManager.getNextRestaurantID());
                n.setText("");
                sf.setText("");
                loc.setText("");
                moc.setText("");

                // clear the selected image
                selectedImageUri = null;
                restaurantImage.setImageResource(
                        android.R.drawable.ic_menu_gallery
                );

            } else {
                // Insert failed (for example a duplicate ID): tell the user
                Toast.makeText(
                        getContext(),
                        "Restaurant could not be added",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // link the Back button to the UI
        backButton = addView.findViewById(R.id.back_to_restaurant_button);

        // return to the Restaurant Screen when the Back button is clicked
        backButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );
        // return the finished form back to Android to display
        return addView;
    }
}
