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

public class AdminEditRestaurant extends Fragment {

    // Declare Variables
    private RestaurantDatabaseManager ResDatabase;
    private TextView response;
    private EditText id, n, sf, loc, moc;
    private Button edit, delete, backButton;
    private ImageView restaurantImage;
    private Button selectRestaurantImageButton;

    // switch that makes the restaurant active (visible to customers) or inactive
    private androidx.appcompat.widget.SwitchCompat activeSwitch;

    // To store the existing and selected Restaurant image
    private Uri selectedImageUri;
    private String existingImageUri;

    // To select an image from the device from launcher
    private ActivityResultLauncher<String[]> imagePicker;

    // Runs when fragment is created
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Open the device file picker to select a restaurant logo
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    // continue only if the user actually picked an image (not cancelled)
                    if (uri != null) {
                        // remember the chosen image so it can be saved with the record
                        selectedImageUri = uri;

                        try {
                            // ask Android to keep read access to this image so it can shown later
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

    // Builds the edit form, loads the selected restaurant and connects the buttons.
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // load the edit-restaurant form layout
        View editView = inflater.inflate(
                R.layout.fragment_admin_edit_restaurant,
                container,
                false
        );

        // link variables with UI controls
        backButton = editView.findViewById(R.id.back_to_select_button);

        // the back button returns to the selection screen.
        backButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        response = editView.findViewById(R.id.response);

        // hide the response message area
        response.setVisibility(View.GONE);

        // link the ID, name, food style, location and minimum order fields
        id = editView.findViewById(R.id.restaurant_ID_txt);
        n = editView.findViewById(R.id.restaurant_name_txt);
        sf = editView.findViewById(R.id.food_style_txt);
        loc = editView.findViewById(R.id.location_txt);
        moc = editView.findViewById(R.id.min_order_charge_txt);

        // link the Confirm Edit and Delete buttons
        edit = editView.findViewById(R.id.confirm_edit_button);
        delete = editView.findViewById(R.id.delete_edit_Button);

        // link the restaurant image controls
        restaurantImage = editView.findViewById(R.id.restaurant_image);
        if (restaurantImage != null) {
            restaurantImage.setImageURI(selectedImageUri);
        }

        selectRestaurantImageButton = editView.findViewById(R.id.select_restaurant_image_button);

        // open the image picker to choose a new logo
        selectRestaurantImageButton = editView.findViewById(R.id.select_restaurant_image_button);
        if (selectRestaurantImageButton != null) {
            selectRestaurantImageButton.setOnClickListener(v ->
                    imagePicker.launch(new String[]{"image/*"}));
        }

        // link the active switch and update its text whenever it is flicked on or off
        activeSwitch = editView.findViewById(R.id.active_switch);
        activeSwitch.setOnCheckedChangeListener((button, isChecked) -> updateActiveText(isChecked));

        // open restaurant database
        ResDatabase = new RestaurantDatabaseManager(getContext());

        // Retrieve Bundle from AdminSelectEditRestaurant containing Restaurant ID
        Bundle bundle = this.getArguments();

        if (bundle != null) {

            String passedRestaurantID = bundle.getString("RestaurantID");

            if (passedRestaurantID != null) {
                // Fill the form with this restaurant's saved details
                LoadResInfo(passedRestaurantID);
            } else {
                Toast.makeText(
                        getContext(),
                        "Restaurant ID was not provided",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {
            Toast.makeText(
                    getContext(),
                    "Restaurant record was not selected",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // update restaurant record when the Edit button is clicked
        edit.setOnClickListener(v -> {
            updateResInfo();
        });

        // delete restaurant record when the Delete button is clicked
        delete.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Restaurant")
                    .setMessage("Are you sure you want to delete this restaurant?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        deleteRes();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        return editView; // Return the updated edit-restaurant screen view to be displayed
    }

    // Show whether the restaurant is active or inactive next to the switch
    private void updateActiveText(boolean isActive) {
        activeSwitch.setText(isActive ? "Restaurant is active" : "Restaurant is inactive");
    }

    // Choose a bundled fallback logo based on keywords in the restaurant name
    private int getRestaurantFallbackImage(String restaurantName) {

        if (restaurantName == null) {
            return android.R.drawable.ic_menu_gallery;
        }

        String normalized = restaurantName.trim().toLowerCase(java.util.Locale.ROOT);

        if (normalized.contains("krusty") || normalized.contains("krab")) {
            return R.drawable.krusty_krab_logo;
        } else if (normalized.contains("woolworth") || normalized.contains("woolies")) {
            return R.drawable.woolies_logo;
        } else if (normalized.contains("thai paragon")) {
            return R.drawable.thai_paragon_logo;
        } else if (normalized.contains("coles")) {
            return R.drawable.coles_logo;
        }

        return android.R.drawable.ic_menu_gallery;
    }

    // Loading Resources of Restaurant
    private void LoadResInfo(String restaurantID) {

        // look up the restaurant row by its ID
        Cursor cursor = ResDatabase.getResByID(restaurantID);

        if (cursor != null && cursor.moveToFirst()) {

            // copy each column of the row into the matching form field
            id.setText(cursor.getString(0));
            n.setText(cursor.getString(1));
            sf.setText(cursor.getString(2));
            loc.setText(cursor.getString(3));
            moc.setText(String.valueOf(cursor.getDouble(4)));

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
                int fallbackImage = getRestaurantFallbackImage(cursor.getString(1));

                Glide.with(this)
                        .load(existingImageUri)
                        .placeholder(fallbackImage)
                        .error(fallbackImage)
                        .fallback(fallbackImage)
                        .fitCenter()
                        .into(restaurantImage);
            }
            cursor.close();

        } else {
            Toast.makeText(
                    getContext(),
                    "Restaurant could not be found",
                    Toast.LENGTH_SHORT
            ).show();
            if (cursor != null) {
                cursor.close();
            }
        }
        // Prevent the primary key from being changed
        id.setEnabled(false);
    }

    // Updating Restaurant Records
    private void updateResInfo() {

        // Read the current values from the form
        String restaurantID = id.getText().toString().trim();
        String name = n.getText().toString().trim();
        String style = sf.getText().toString().trim();
        String location = loc.getText().toString().trim();
        String minOrderChargeText = moc.getText().toString().trim();

        // Make sure no fields are empty
        if (name.isEmpty() || style.isEmpty()
                || location.isEmpty() || minOrderChargeText.isEmpty()) {

            Toast.makeText(
                    getContext(),
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
            ).show();

            return; // Input failed: empty fields
        }

        double minOrderCharge;

        try {
            minOrderCharge = Double.parseDouble(minOrderChargeText);
            if (minOrderCharge < 0) {
                Toast.makeText(
                        getContext(),
                        "Minimum order charge cannot be negative",
                        Toast.LENGTH_SHORT
                ).show();
                return; // Input failed: charge cannot be negative
            }
        } catch (NumberFormatException e) {
            Toast.makeText(
                    getContext(),
                    "Please enter a valid minimum order charge",
                    Toast.LENGTH_SHORT
            ).show();
            return; // Input failed: needs valid charge
        }

        /*
            Use the newly selected image if one was chosen.
            Otherwise, keep the existing restaurant image.
        */
        String imageUri = selectedImageUri != null
                ? selectedImageUri.toString()
                : existingImageUri;

        // Save the changes; the result is how many rows were updated
        int rowsUpdated = ResDatabase.updateRowsRestaurant(
                restaurantID,
                name,
                style,
                location,
                minOrderCharge,
                imageUri
        );

        // Success: confirm and remember the new image as the saved one
        if (rowsUpdated > 0) {
            // save whether the restaurant is active or inactive
            ResDatabase.setRestaurantActive(restaurantID, activeSwitch.isChecked());
            Toast.makeText(
                    getContext(),
                    "Restaurant updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Update the existing image URI
            existingImageUri = imageUri;
            selectedImageUri = null;

        } else {
            // No rows changed: tell the user the update failed.
            Toast.makeText(
                    getContext(),
                    "Restaurant could not be updated",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Deleting Restaurant Records
    private void deleteRes() {

        // get the ID of the restaurant being edited
        String restaurantID = id.getText().toString();

        // delete the matching row; the result is how many rows were removed
        int rowsDeleted = ResDatabase.deleteRes(restaurantID);

        // Success: confirm and go back to the previous screen.
        if (rowsDeleted > 0) {
            Toast.makeText(
                    getContext(),
                    "Restaurant deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Close this edit fragment and return to the previous selection screen
            requireActivity().getSupportFragmentManager().popBackStack();

        } else {
            // Nothing was deleted: tell the user.
            Toast.makeText(
                    getContext(),
                    "Restaurant could not be deleted",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}