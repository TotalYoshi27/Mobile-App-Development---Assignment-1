package com.example.assignment1;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.MyViewHolder>{

    private ArrayList<String> data;

    public CustomAdapter (ArrayList<String> data){ //constructor read in data
        this.data = data;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //infalte rowlayout and return a row in the list
        View rowItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.rowlayout, parent, false);
        return new MyViewHolder(rowItem);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        //assign data to row/holder at a particular position
        String s = data.get(position);
        String[] columns = s.split("\\|", -1);

        holder.idText.setText(getColumn(columns, 0));
        holder.nameText.setText(getColumn(columns, 1));
        holder.typeText.setText(getColumn(columns, 2));
        holder.locationText.setText(getColumn(columns, 3));
        holder.priceText.setText(getColumn(columns, 4));

        //on click
        holder.itemView.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "position : " + position + " text : " + s, Toast.LENGTH_SHORT).show();
        });
    }

    private String getColumn(String[] columns, int index) {
        return index < columns.length ? columns[index] : "";
    }

    @Override
    public int getItemCount() { //count the number of rows
        return data.size();
    }

    //viewHolder class to display a row
    public static class MyViewHolder extends RecyclerView.ViewHolder  {
        private TextView idText;
        private TextView nameText;
        private TextView typeText;
        private TextView locationText;
        private TextView priceText;

        public MyViewHolder(View view) { //constructor
            super(view);

            idText = view.findViewById(R.id.columnId);
            nameText = view.findViewById(R.id.columnName);
            typeText = view.findViewById(R.id.columnType);
            locationText = view.findViewById(R.id.columnLocation);
            priceText = view.findViewById(R.id.columnPrice);
        }
    }
}
