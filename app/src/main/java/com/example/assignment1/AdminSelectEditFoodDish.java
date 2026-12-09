
package com.example.assignment1;

import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class AdminSelectEditFoodDish extends Fragment {

    // Declare variables
    private Spinner foodDishSpinner;
    private List<String> foodDishID;
    private FoodDishDatabaseManager mydManager;
    private Button editFoodDishButton, backToViewFoodDishButton;

    // Builds the screen: fills the dropdown with food/dish IDs and sets up the Edit and Back buttons
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // inflate the layout for this fragment
        View editView = inflater.inflate(
                R.layout.fragment_admin_select_edit_food_dish,
                container,
                false
        );

        // link variable names declared on top with the UI controls
        foodDishSpinner = editView.findViewById(R.id.food_dish_spinner);
        editFoodDishButton = editView.findViewById(R.id.editFoodDishButton);
        backToViewFoodDishButton = editView.findViewById(R.id.backToViewFoodDishButton);

        // return to the FoodDish records screen
        backToViewFoodDishButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        // open the database and prepare an empty list for the IDs
        mydManager = new FoodDishDatabaseManager(requireContext());
        foodDishID = new ArrayList<>();

        // Retrieve all Food/Dish IDs from FoodDishDatabaseManager
        Cursor cursor = mydManager.getAllFoodDishRecords();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                // read this row's food_dish_ID (column 0) and add it to the list.
                String foodDishId = cursor.getString(
                            cursor.getColumnIndexOrThrow("food_dish_ID")
                );

                foodDishID.add(foodDishId);
            }
            cursor.close();
        }

        // set up Spinner with existing Food/Dish IDs
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                foodDishID
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        foodDishSpinner.setAdapter(adapter);

        // check if there are any Food/Dish records
        if (foodDishID.isEmpty()) {
            // there is nothing to edit, so disable the Edit button
            editFoodDishButton.setEnabled(false);
            Toast.makeText(
                    getContext(),
                    "No Food/Dish records available to edit",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // Open the selected Food/Dish when the Edit button is clicked
        editFoodDishButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (foodDishID.isEmpty()) {
                    Toast.makeText(
                            getContext(),
                            "No Food/Dish records available to edit",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                // get the ID currently chosen in the dropdown
                String selectedFoodDishId = foodDishSpinner.getSelectedItem().toString();

                // package the chosen ID so the edit fragment can read it
                Bundle bundle = new Bundle();
                bundle.putString("FoodDishID", selectedFoodDishId);

                // create the edit fragment and hand it the ID
                AdminEditFoodDish editFoodDish = new AdminEditFoodDish();
                editFoodDish.setArguments(bundle);

                // create an instance of FragmentManager
                androidx.fragment.app.FragmentManager fm =
                        requireActivity().getSupportFragmentManager();

                /*
                    create a FragmentTransaction to begin the transaction and replace the Fragment
                    with new Fragment
                */
                FragmentTransaction fragmentTransaction = fm.beginTransaction();

                fragmentTransaction.replace(
                        R.id.frameLayout,
                        editFoodDish
                );

                // let the Back button return to this selection screen
                fragmentTransaction.addToBackStack(null);
                fragmentTransaction.commit();
            }
        });

        // return the finished view back to Android to display
        return editView;
    }
}
