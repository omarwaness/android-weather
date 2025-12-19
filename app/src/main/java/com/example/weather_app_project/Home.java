package com.example.weather_app_project;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.weather_app_project.database.DatabaseManager;
import com.example.weather_app_project.database.LocationOpenHelper;
import com.example.weather_app_project.helpers.LocationAdapter;
import com.example.weather_app_project.model.Location;

import java.util.ArrayList;
import java.util.List;

public class Home extends AppCompatActivity {

    private EditText searchBar;
    private ListView locationsList;
    private DatabaseManager dbManager;
    private Location[] currentLocations; // Store the data from the DB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize the Database Manager
        dbManager = new DatabaseManager(this);

        searchBar = findViewById(R.id.home_searchbar);
        searchBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {

                String cityInput = searchBar.getText().toString().trim();

                if (!cityInput.isEmpty()) {
                    // Navigate to Details page with the new city name
                    navigateToDetails(cityInput);
                    // Clear the search bar immediately
                    searchBar.setText("");
                    return true; // Consume the event
                } else {
                    Toast.makeText(Home.this, "Please enter a city name.", Toast.LENGTH_SHORT).show();
                }
            }
            return false; // Let the system handle other actions
        });


        locationsList = findViewById(R.id.home_list);

        // NOTE: The click listener uses the 'currentLocations' array, which will be populated in onResume()
        locationsList.setOnItemClickListener((parent, view, position, id) -> {
            if (currentLocations != null && position < currentLocations.length) {
                Location selectedLocation = currentLocations[position];
                String locationName = selectedLocation.getCity();
                // redirect to the details page
                Intent intent = new Intent(this, Details.class);
                intent.putExtra("location", locationName);
                startActivity(intent);
            }
        });

        // No need to load data here, onResume() will handle the first load.
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load or refresh the list every time the Home screen comes to the foreground
        loadLocationsFromDatabase();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // If your DatabaseManager has an internal open/close mechanism,
        // it's good practice to close it completely here if no longer needed.
        // For simplicity, we assume the DB is closed after each operation,
        // but adding a close here for helper is safer.
        // dbManager.close(); // Only call this if you manage the DB connection globally
    }

    private void loadLocationsFromDatabase() {
        dbManager.open();

        // Retrieve all locations as a Cursor
        Cursor cursor = dbManager.getAllLocations();

        List<Location> locationList = new ArrayList<>();

        if (cursor != null && cursor.moveToFirst()) {
            // Get column indices once
            int idIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_ID);
            int cityIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_CITY);
            int countryIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_COUNTRY);
            int tempIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_TEMPERATURE);

            do {
                // Extract values
                long id = cursor.getLong(idIndex);
                String city = cursor.getString(cityIndex);
                String country = cursor.getString(countryIndex);
                double temperature = cursor.getDouble(tempIndex);

                // Create and add Location object
                locationList.add(new Location(id, city, country, temperature));
            } while (cursor.moveToNext());
        }

        if (cursor != null) {
            cursor.close();
        }
        dbManager.close();

        // Convert List to Array for the Adapter
        currentLocations = locationList.toArray(new Location[0]);

        // Update the ListView
        LocationAdapter adapter = new LocationAdapter(this, currentLocations);
        locationsList.setAdapter(adapter);

        if (currentLocations.length == 0) {
            // Optional: Provide feedback if the list is empty
            Toast.makeText(this, "No saved locations. Search for one!", Toast.LENGTH_LONG).show();
        }
    }
    private void navigateToDetails(String locationName) {
        Intent intent = new Intent(this, Details.class);
        intent.putExtra("location", locationName);
        startActivity(intent);
    }
}