package com.example.assignment1;

import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import java.util.ArrayList;
import java.util.List;

import android.widget.Button;
import android.widget.Toast;

public class AdminSelectEditRestaurant extends Fragment {

    // Declare variables
    private Spinner restaurantSpinner;
    private List<String> restaurantID;
    private RestaurantDatabaseManager mydManager;
    private Button editRestaurantButton, backToViewResButton;;

    // Builds the screen: fills the dropdown with restaurant IDs and sets up the Edit and Back buttons
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // inflate the layout for this fragment
        View editView = inflater.inflate(R.layout.fragment_admin_select_edit_restaurant, container, false);

        // link variable names declared on top with the UI controls
        restaurantSpinner = editView.findViewById(R.id.restaurant_spinner);
        editRestaurantButton = editView.findViewById(R.id.editRestaurantButton);
        backToViewResButton = editView.findViewById(R.id.backToViewRestaurantButton);

        // return to the Restaurant records screen
        backToViewResButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        // open the database and prepare an empty list for the IDs
        mydManager = new RestaurantDatabaseManager(getContext());
        restaurantID = new ArrayList<>();

        // retrieve all Restaurant IDs from RestaurantDatabaseManager
        Cursor cursor = mydManager.getAllResRecords();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                // read this row's restaurant_ID (column 0) and add it to the list.
                String restaurantId = cursor.getString(0);
                restaurantID.add(restaurantId);
            }
            cursor.close();
        }

        // set up Spinner with existing Restaurant IDs
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                restaurantID
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        restaurantSpinner.setAdapter(adapter);

        // check if there are any restaurant records
        if (restaurantID.isEmpty()) {
            // there is nothing to edit, so disable the Edit button
            editRestaurantButton.setEnabled(false);
            Toast.makeText(getContext(), "No restaurants available to edit", Toast.LENGTH_SHORT).show();
        }

        // Open the selected restaurant when the Edit button is clicked
        editRestaurantButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (restaurantID.isEmpty()) {
                    Toast.makeText(getContext(), "No restaurants available to edit", Toast.LENGTH_SHORT).show();
                    return;
                }

                // get the ID currently chosen in the dropdown
                String selectedRestaurantId = restaurantSpinner.getSelectedItem().toString();

                // package the chosen ID so the edit fragment can read it
                Bundle bundle = new Bundle();
                bundle.putString("RestaurantID", selectedRestaurantId);

                // create the edit fragment and hand it the ID
                AdminEditRestaurant editRestaurant = new AdminEditRestaurant();
                editRestaurant.setArguments(bundle);

                // create an instance of FragmentManager
                androidx.fragment.app.FragmentManager fm = getActivity().getSupportFragmentManager();

                /*
                    create a FragmentTransaction to begin the transaction and replace the Fragment
                    with new Fragment
                */
                FragmentTransaction fragmentTransaction = fm.beginTransaction();
                fragmentTransaction.replace(R.id.frameLayout, editRestaurant);

                // let the Back button return to this selection screen
                fragmentTransaction.addToBackStack(null);
                fragmentTransaction.commit(); // save the changes
            }
        });

        // return the finished view back to Android to display
        return editView;
    }
}