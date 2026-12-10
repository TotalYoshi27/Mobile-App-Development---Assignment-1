package com.example.assignment1;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;

public class AdminViewFoodDish extends Fragment {
    // Declare Variables
    private FoodDishDatabaseManager mydManger;
    private TextView displayMessage;
    RecyclerView FoodDishRecord;
    private Button clearRecords;

    // The food/dish records, as 'id|name|restaurant|ingredients|price' strings, shown in the list.
    ArrayList<String> tableContent;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    // To view FoodDish Table
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View manageView = inflater.inflate(R.layout.fragment_admin_view_food_dish, container, false);
        mydManger = new FoodDishDatabaseManager(getActivity());
        mydManger.openReadable(); // reopen the database for reading

        // link variable names declared on top with the UI controls
        displayMessage = manageView.findViewById(R.id.dis_response);
        FoodDishRecord = manageView.findViewById(R.id.prodRec);
        clearRecords = manageView.findViewById(R.id.clearRec);

        displayMessage.setText("The rows in the Food/Dish table are:");

        // retrieve and display the current records immediately when the screen opens
        tableContent = mydManger.retrieveRowsFoodDish();

        // the adapter turns each record string into one row of the list
        CustomAdapter recordAdapter = new CustomAdapter(tableContent);

        // arrange the rows in a simple vertical list
        FoodDishRecord.setLayoutManager(new LinearLayoutManager(getActivity()));
        FoodDishRecord.setAdapter(recordAdapter);
        // draw a divider line between rows
        FoodDishRecord.addItemDecoration(new DividerItemDecoration(getActivity(), DividerItemDecoration.VERTICAL));

        // to clear records of Food/Dish
        clearRecords.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Delete All Food/Dishes")
                    .setMessage("This will permanently delete ALL food/dish records. Are you sure?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        mydManger.clearRecords();
                        displayMessage.setText("All Records are removed");
                        tableContent.clear();// delete every food/dish row from the database.
                        // tell the list to redraw so it appears empty.
                        if (FoodDishRecord.getAdapter() != null) {
                            FoodDishRecord.getAdapter().notifyDataSetChanged();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
        // hand the finished view back to Android to display
        return manageView;
    }

    // Runs when the fragment's view is destroyed: close the database connection
    @Override
    public void onDestroyView() {
        if (mydManger != null) {
            mydManger.close();
        }
        super.onDestroyView();
    }
}