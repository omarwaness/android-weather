package com.example.weather_app_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.weather_app_project.helpers.ForecastAdapter;
import com.example.weather_app_project.helpers.ForecastApiCall;

public class Forecast extends AppCompatActivity {

    private ListView forecastListView;
    private TextView titleTextView;
    private String currentCity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forecast);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Initialize Views
        TextView goBack = findViewById(R.id.go_back_to_details);
        titleTextView = findViewById(R.id.forecast_title);

        // --- The new ListView ---
        forecastListView = findViewById(R.id.forecast_list);
        // NOTE: You need to add this ListView to your main XML layout with id="@id/forecast_list"

        // 2. Get city name from Intent (it comes from Details activity)
        Intent intent = getIntent();
        currentCity = intent.getStringExtra("location");

        if (currentCity == null || currentCity.isEmpty()) {
            currentCity = "London"; // Default backup
        }

        // Update the title
        titleTextView.setText("5-Day Forecast for " + currentCity);

        // 3. Back Button Logic
        goBack.setOnClickListener(v -> finish());

        // 4. Fetch the data
        getForecastData(currentCity);
    }

    private void getForecastData(String city) {
        // Run network call on a background thread
        new Thread(() -> {
            ForecastApiCall api = new ForecastApiCall(city);
            final ForecastApiCall.DailyForecast[] forecasts = api.getForecast();

            // Update UI on the main thread
            runOnUiThread(() -> {
                if (forecasts != null && forecasts.length > 0) {
                    // Populate the ListView
                    ForecastAdapter adapter = new ForecastAdapter(this, forecasts);
                    forecastListView.setAdapter(adapter);
                } else {
                    Toast.makeText(this, "Could not fetch forecast for " + city + ". Check API Key or city name.", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }
}