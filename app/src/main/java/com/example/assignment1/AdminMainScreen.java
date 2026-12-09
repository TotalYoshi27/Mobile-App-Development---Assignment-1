package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class AdminMainScreen extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // attach the admin main screen layout.
        setContentView(R.layout.activity_admin_main_screen);
    }
    // Open Admin Restaurant Screen
    public void toResScreen(View v) {
        Intent nextIntent = new Intent(AdminMainScreen.this, AdminRestaurantScreen.class);
        startActivity(nextIntent);
    }
    // Open Admin Food Dish ScreenScreen
    public void toFoodDishScreen(View v) {
        Intent nextIntent = new Intent(AdminMainScreen.this, AdminFoodDishScreen.class);
        startActivity(nextIntent);
    }

    // Return to the login screen and clear the admin screens from the back stack.
    public void logout(View v) {
        Intent loginIntent = new Intent(AdminMainScreen.this, LoginScreen.class);
        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(loginIntent);
        finish(); // close this screen so it is removed from the back stack.
    }
}