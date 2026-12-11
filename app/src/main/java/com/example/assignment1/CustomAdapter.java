package com.example.assignment1;


import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.MyViewHolder>{

    // The records to display; each string looks like 'id|name|type|location|price|status'.
    private ArrayList<String> data;
    // Constructor - Store the list of records to display in the RecyclerView
    public CustomAdapter (ArrayList<String> data){ //constructor read in data
        this.data = data;
    }

    // Called when the list needs a new row: creates it from rowlayout.xml.
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // inflate rowlayout and return a row in the list - Creates the empty row layout
        View rowItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.rowlayout, parent, false);
        return new MyViewHolder(rowItem);
    }

    // Called to fill a row with the record at the given position.
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        // assign data to row/holder at a particular position
        String s = data.get(position);
        // splits the record at each'|'
        String[] columns = s.split("\\|", -1);

        // put each column value into the matching TextView in the row.
        holder.idText.setText(getColumn(columns, 0));
        holder.nameText.setText(getColumn(columns, 1));
        holder.typeText.setText(getColumn(columns, 2));
        holder.locationText.setText(getColumn(columns, 3));
        holder.priceText.setText(getColumn(columns, 4));

        // show the status, green for Active and red for Inactive
        String status = getColumn(columns, 5);
        holder.statusText.setText(status);
        holder.statusText.setTextColor("Active".equals(status)
                ? Color.rgb(46, 125, 50)
                : Color.rgb(198, 40, 40));

        //on click
        holder.itemView.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "position : " + position + " text : " + s, Toast.LENGTH_SHORT).show();
        });
    }

    // Safely returns a column by index, or empty text if the record is too short.
    private String getColumn(String[] columns, int index) {
        return index < columns.length ? columns[index] : "";
    }

    // Count the number of rows
    @Override
    public int getItemCount() { //count the number of rows
        return data.size();
    }

    // ViewHolder class to display a row
    public static class MyViewHolder extends RecyclerView.ViewHolder  {
        private TextView idText;
        private TextView nameText;
        private TextView typeText;
        private TextView locationText;
        private TextView priceText;
        private TextView statusText;

        public MyViewHolder(View view) { //constructor
            super(view);

            // find each TextView in the row layout and keep a reference to it.
            idText = view.findViewById(R.id.columnId);
            nameText = view.findViewById(R.id.columnName);
            typeText = view.findViewById(R.id.columnType);
            locationText = view.findViewById(R.id.columnLocation);
            priceText = view.findViewById(R.id.columnPrice);
            statusText = view.findViewById(R.id.columnStatus);
        }
    }
}