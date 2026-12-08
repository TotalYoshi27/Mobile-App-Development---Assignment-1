package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

public class FoodDishScreenV2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_dish_screen_v2);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Display the application name only once.
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Display the Food/Dish records immediately when this screen opens.
        if (savedInstanceState == null) {
            loadFragment(new ViewFoodDish());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.fooddish, menu);
        return true;
    }

    // To link menu items to Food/Dish pages.
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.addFoodDishRecord) {
            // Load Add Food/Dish fragment.
            loadFragment(new AddFoodDish());
            return true;

        } else if (id == R.id.editFoodDishRecord) {
            // Load Edit Food/Dish fragment.
            loadFragment(new SelectEditFoodDish());
            return true;

        } else if (id == R.id.adminHome) {
            // Return to the main admin screen.
            Intent nextIntent = new Intent(
                    FoodDishScreenV2.this,
                    MainAdminScreen.class
            );

            startActivity(nextIntent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // To transition to the next fragment.
    public void loadFragment(Fragment fragment) {
        androidx.fragment.app.FragmentManager fm =
                getSupportFragmentManager();
        FragmentTransaction fragmentTransaction =
                fm.beginTransaction();
        fragmentTransaction.replace(R.id.frameLayout, fragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }
}
