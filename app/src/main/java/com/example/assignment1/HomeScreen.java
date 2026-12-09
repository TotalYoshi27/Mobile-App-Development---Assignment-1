package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class HomeScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_screen);
    }
    // Takes user to login Screen
    public void loginScreen(View v) {
        // describe the move from this screen to the login screen.
        Intent nextIntent = new Intent(HomeScreen.this, LoginScreen.class);
        // open the login screen.
        startActivity(nextIntent);
    }
}