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

public class AdminEditRestaurant extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    // Declare Variables
    private RestaurantDatabaseManager ResDatabase;
    private TextView response;
    private EditText id, n, sf, loc, moc;
    private Button edit, delete, backButton;

    // Variables for restaurant image
    private ImageView restaurantImage;
    private Button selectRestaurantImageButton;
    private Uri selectedImageUri;
    private String existingImageUri;
    private ActivityResultLauncher<String[]> imagePicker;

    public AdminEditRestaurant() {
        // Required empty public constructor
    }

    public static AdminEditRestaurant newInstance(String param1, String param2) {
        AdminEditRestaurant fragment = new AdminEditRestaurant();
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

        View editView = inflater.inflate(
                R.layout.fragment_admin_edit_restaurant,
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

        id = editView.findViewById(R.id.restaurant_ID_txt);
        n = editView.findViewById(R.id.restaurant_name_txt);
        sf = editView.findViewById(R.id.food_style_txt);
        loc = editView.findViewById(R.id.location_txt);
        moc = editView.findViewById(R.id.min_order_charge_txt);

        edit = editView.findViewById(R.id.confirm_edit_button);
        delete = editView.findViewById(R.id.delete_edit_Button);

        // Link the restaurant image controls
        restaurantImage = editView.findViewById(R.id.restaurant_image);

        selectRestaurantImageButton =
                editView.findViewById(R.id.select_restaurant_image_button);

        selectRestaurantImageButton.setOnClickListener(v -> {
            imagePicker.launch(new String[]{"image/*"});
        });

        ResDatabase = new RestaurantDatabaseManager(getContext());

        // Retrieve Bundle from SelectEditRestaurantV2 containing Restaurant ID
        Bundle bundle = this.getArguments();

        if (bundle != null) {

            String passedRestaurantID = bundle.getString("RestaurantID");

            if (passedRestaurantID != null) {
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

        // Update restaurant record when the Edit button is clicked
        edit.setOnClickListener(v -> {
            updateResInfo();
        });

        // Delete restaurant record when the Delete button is clicked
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

        return editView;
    }

    // Attempt at loading Resources of Restaurant
    private void LoadResInfo(String restaurantID) {

        Cursor cursor = ResDatabase.getResByID(restaurantID);

        if (cursor != null && cursor.moveToFirst()) {

            id.setText(cursor.getString(0));
            n.setText(cursor.getString(1));
            sf.setText(cursor.getString(2));
            loc.setText(cursor.getString(3));
            moc.setText(String.valueOf(cursor.getDouble(4)));

            // Retrieve the existing restaurant image URI
            int imageColumnIndex = cursor.getColumnIndex("image_uri");

            if (imageColumnIndex != -1) {

                existingImageUri = cursor.getString(imageColumnIndex);

                if (existingImageUri != null && !existingImageUri.isEmpty()) {
                    restaurantImage.setImageURI(Uri.parse(existingImageUri));
                } else {
                    restaurantImage.setImageResource(
                            android.R.drawable.ic_menu_gallery
                    );
                }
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

    // Attempt at updating Restaurant Records
    private void updateResInfo() {

        String restaurantID = id.getText().toString().trim();
        String name = n.getText().toString().trim();
        String style = sf.getText().toString().trim();
        String location = loc.getText().toString().trim();
        String minOrderChargeText = moc.getText().toString().trim();

        if (name.isEmpty() || style.isEmpty()
                || location.isEmpty() || minOrderChargeText.isEmpty()) {

            Toast.makeText(
                    getContext(),
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
            ).show();

            return;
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

        // Use the newly selected image if one was chosen.
        // Otherwise, keep the existing restaurant image.
        String imageUri = selectedImageUri != null
                ? selectedImageUri.toString()
                : existingImageUri;

        int rowsUpdated = ResDatabase.updateRowsRestaurant(
                restaurantID,
                name,
                style,
                location,
                minOrderCharge,
                imageUri
        );

        if (rowsUpdated > 0) {

            Toast.makeText(
                    getContext(),
                    "Restaurant updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            existingImageUri = imageUri;
            selectedImageUri = null;

        } else {

            Toast.makeText(
                    getContext(),
                    "Restaurant could not be updated",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Attempt at deleting Restaurant Records
    private void deleteRes() {

        String restaurantID = id.getText().toString();

        int rowsDeleted = ResDatabase.deleteRes(restaurantID);

        if (rowsDeleted > 0) {

            Toast.makeText(
                    getContext(),
                    "Restaurant deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            requireActivity().getSupportFragmentManager().popBackStack();

        } else {

            Toast.makeText(
                    getContext(),
                    "Restaurant could not be deleted",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
