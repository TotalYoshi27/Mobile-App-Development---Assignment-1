package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;


public class MainCustomerScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_customer_screen);

        findViewById(R.id.viewPastOrders).setOnClickListener(v -> viewPastOrders());
        findViewById(R.id.customerLogout).setOnClickListener(v -> logout());
    }

    public void toOrderScreen(View v) {
        Intent nextIntent = new Intent(MainCustomerScreen.this, OrderScreen.class);
        startActivity(nextIntent);
    }

    // Open the dedicated screen containing previously confirmed customer orders.
    private void viewPastOrders() {
        Intent intent = new Intent(MainCustomerScreen.this, PastOrdersActivity.class);
        startActivity(intent);
    }

    // Return to the login screen and clear the customer screens from the back stack.
    private void logout() {
        Intent loginIntent = new Intent(MainCustomerScreen.this, LoginScreen.class);
        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(loginIntent);
        finish();
    }

}
