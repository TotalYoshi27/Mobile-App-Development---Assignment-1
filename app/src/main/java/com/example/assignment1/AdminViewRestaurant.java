package com.example.assignment1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AdminViewRestaurant extends Fragment {
    // Declare Variables
    private RestaurantDatabaseManager mydManger;
    private TextView displayMessage;
    RecyclerView RestaurantRecord;
    private Button clearRecords;

    // The restaurant records, as 'id|name|style|location|minimum' strings, shown in the list.
    ArrayList<String> tableContent;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    // To view Restaurant Table
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View manageView = inflater.inflate(R.layout.fragment_admin_view_restaurant, container, false);
        mydManger = new RestaurantDatabaseManager(getActivity());
        mydManger.openReadable(); // reopen the database for reading

        // link variable names declared on top with the UI controls
        displayMessage = manageView.findViewById(R.id.dis_response);
        RestaurantRecord = manageView.findViewById(R.id.prodRec);
        clearRecords = manageView.findViewById(R.id.clearRec);

        displayMessage.setText("The rows in the Restaurant table are:");

        // retrieve and display the current records immediately when the screen opens
        tableContent = mydManger.retrieveRowsRestaurant();

        // the adapter turns each record string into one row of the list
        CustomAdapter recordAdapter = new CustomAdapter(tableContent);

        // arrange the rows in a simple vertical list
        RestaurantRecord.setLayoutManager(new LinearLayoutManager(getActivity()));
        RestaurantRecord.setAdapter(recordAdapter);
        // draw a divider line between rows
        RestaurantRecord.addItemDecoration(new DividerItemDecoration(getActivity(), DividerItemDecoration.VERTICAL));

        // to clear records of Restaurant
        clearRecords.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Delete All Restaurants")
                    .setMessage("This will permanently delete ALL restaurant records. Are you sure?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        mydManger.clearRecordsRestaurant();
                        displayMessage.setText("All Records are removed");
                        tableContent.clear();// delete every restaurant row from the database.
                        // tell the list to redraw so it appears empty.
                        if (RestaurantRecord.getAdapter() != null) {
                            RestaurantRecord.getAdapter().notifyDataSetChanged();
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