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

public class AdminFoodDishScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_food_dish_screen);

        // use toolbar to show menu
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // display the application name only once
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // display the Food/Dish records immediately when this screen opens
        if (savedInstanceState == null) {
            loadFragment(new AdminViewFoodDish());
        }
    }

    // Builds the toolbar menu from menu/fooddish.xml
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.fooddish, menu);
        return true;
    }

    // To link menu items to Food/Dish pages
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId(); // find which item is tapped by user

        if (id == R.id.addFoodDishRecord) {
            // load Add Food/Dish fragment
            loadFragment(new AdminAddFoodDish());
            return true;

        } else if (id == R.id.editFoodDishRecord) {
            // load Edit Food/Dish fragment
            loadFragment(new AdminSelectEditFoodDish());
            return true;

        } else if (id == R.id.adminHome) {
            // return to the main admin screen
            Intent nextIntent = new Intent(
                    AdminFoodDishScreen.this,
                    AdminMainScreen.class
            );

            startActivity(nextIntent);
            finish();
            return true;
        }
        // let Android handle any menu item not handled above
        return super.onOptionsItemSelected(item);
    }

    // To transition to the next fragment.
    public void loadFragment(Fragment fragment) {

        // get the manager that controls the fragments inside this screen.
        androidx.fragment.app.FragmentManager fm =
                getSupportFragmentManager();
        FragmentTransaction fragmentTransaction =
                fm.beginTransaction();

        // swap whatever is in the frame with the new fragment.
        fragmentTransaction.replace(R.id.frameLayout, fragment);
        // remember this step so the Back button returns to the previous fragment.
        fragmentTransaction.addToBackStack(null);
        // apply the change of fragments
        fragmentTransaction.commit();
    }
}
