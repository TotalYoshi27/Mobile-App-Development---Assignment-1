package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;


public class CustomerMainScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_main_screen);

        findViewById(R.id.viewPastOrders).setOnClickListener(v -> viewPastOrders());
        findViewById(R.id.customerLogout).setOnClickListener(v -> logout());
    }

    public void toOrderScreen(View v) {
        Intent nextIntent = new Intent(CustomerMainScreen.this, CustomerOrderScreen.class);
        startActivity(nextIntent);
    }

    // Open the dedicated screen containing previously confirmed customer orders.
    private void viewPastOrders() {
        Intent intent = new Intent(CustomerMainScreen.this, CustomerPastOrderScreen.class);
        startActivity(intent);
    }

    // Return to the login screen and clear the customer screens from the back stack.
    private void logout() {
        Intent loginIntent = new Intent(CustomerMainScreen.this, LoginScreen.class);
        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(loginIntent);
        finish();
    }

}
