package com.example.weather_app_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.weather_app_project.database.DatabaseManager;
import com.example.weather_app_project.helpers.WeatherApiCall;
import com.example.weather_app_project.model.Location;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Details extends AppCompatActivity {

    private TextView temperatureTextView;
    private TextView descriptionTextView;
    private TextView windValue;
    private TextView windTitle;
    private TextView humidityValue;
    private TextView humidityTitle;
    private TextView pressureValue;
    private TextView pressureTitle;
    private TextView precipitationValue;
    private TextView precipitationTitle;
    private TextView sunriseTimeTextView;
    private TextView sunsetTimeTextView;

    private DatabaseManager dbManager;
    private String currentCityName;
    private String currentCountryName = "Unknown"; // Default value, ideally fetched from API if available
    private double currentTemperature = Double.NaN; // Use Double.NaN to indicate no valid data



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Initialize Main Views
        TextView titleTextView = findViewById(R.id.forecast_title);
        temperatureTextView = findViewById(R.id.temperature);
        descriptionTextView = findViewById(R.id.description);

        // 2. Initialize Detail Grid Views
        // Wind
        View windCard = findViewById(R.id.card_wind);
        windValue = windCard.findViewById(R.id.detail_value);
        windTitle = windCard.findViewById(R.id.detail_title);

        // Humidity
        View humidityCard = findViewById(R.id.card_humidity);
        humidityValue = humidityCard.findViewById(R.id.detail_value);
        humidityTitle = humidityCard.findViewById(R.id.detail_title);

        // Pressure (New placement)
        View pressureCard = findViewById(R.id.card_pressure);
        pressureValue = pressureCard.findViewById(R.id.detail_value);
        pressureTitle = pressureCard.findViewById(R.id.detail_title);

        // Precipitation (Reusing the ID from the previous grid item)
        View precipitationCard = findViewById(R.id.card_precipitation);
        precipitationValue = precipitationCard.findViewById(R.id.detail_value);
        precipitationTitle = precipitationCard.findViewById(R.id.detail_title);

        // 3. Initialize Sunrise/Sunset Views
        sunriseTimeTextView = findViewById(R.id.sunrise_time);
        sunsetTimeTextView = findViewById(R.id.sunset_time);

        // 4. Back Button Logic
        TextView goBack = findViewById(R.id.go_back_to_details);
        goBack.setOnClickListener(v -> {
            finish();
        });

        // 6. Forecast Button Logic
        Button forecastButton = findViewById(R.id.forecast);
        forecastButton.setOnClickListener(v -> {
            Intent intent = new Intent(Details.this, Forecast.class);
            intent.putExtra("location", currentCityName);
            startActivity(intent);
        });

        dbManager = new DatabaseManager(this);

        // 7. Get Location and Call API
        Intent intent = getIntent();
        String location = intent.getStringExtra("location");

        if (location == null || location.isEmpty()) {
            location = "London"; // Default backup
        }

        titleTextView.setText(location);
        getWeatherData(location);
    }

    private void getWeatherData(String city) {
        new Thread(() -> {
            WeatherApiCall api = new WeatherApiCall(city);
            WeatherApiCall.WeatherData data = api.getWeather();

            runOnUiThread(() -> {
                if (data != null) {
                    // Assign data fields ONLY when 'data' is confirmed not null
                    currentTemperature = data.temperature;
                    currentCityName = data.city;
                    // Safely handle potentially null or missing country data
                    currentCountryName = (data.country != null) ? data.country : "Unknown";

                    populateViews(data);
                } else {
                    Toast.makeText(Details.this, "Error fetching weather for " + city + ". Check city name.", Toast.LENGTH_LONG).show();
                    temperatureTextView.setText("--°");
                    descriptionTextView.setText("Data unavailable");
                    // IMPORTANT: Ensure temp remains NaN or a non-valid state if the API fails
                    currentTemperature = Double.NaN;
                }
            });
        }).start();
    }

    private void populateViews(WeatherApiCall.WeatherData data) {
        // --- 1. Main Weather Card ---

        // Temperature (Displaying in Celsius, as metric was requested in WeatherApiCall)
        int tempInt = (int) Math.round(data.temperature);
        temperatureTextView.setText(String.format(Locale.getDefault(), "%d°C", tempInt));

        // Description (Capitalize first letter)
        String desc = data.description;
        if (desc != null && !desc.isEmpty()) {
            desc = desc.substring(0, 1).toUpperCase(Locale.getDefault()) + desc.substring(1);
        }
        descriptionTextView.setText(desc);


        // --- 2. Detail Grid ---

        // Wind (m/s)
        windTitle.setText("Wind Speed");
        // Using "%.1f" to show one decimal place for better precision than integer.
        windValue.setText(String.format(Locale.getDefault(), "%.1f m/s", data.windSpeed));

        // Humidity (%)
        humidityTitle.setText("Humidity");
        humidityValue.setText(data.humidity + "%");

        // Pressure (hPa)
        pressureTitle.setText("Pressure");
        pressureValue.setText(data.pressure + " hPa");

        // Precipitation (Rain + Snow) in mm
        double totalPrecip = data.rain1h + data.snow1h;
        precipitationTitle.setText("Precipitation (1h)");
        // Displaying in mm (metric unit)
        precipitationValue.setText(String.format(Locale.getDefault(), "%.1f mm", totalPrecip));


        // --- 3. Sunrise/Sunset Card ---

        // Convert Unix timestamps (seconds) to formatted time string (ONLY CONVERSION ALLOWED)
        sunriseTimeTextView.setText(formatUnixTimestamp(data.sunrise));
        sunsetTimeTextView.setText(formatUnixTimestamp(data.sunset));
    }

    /**
     * Converts a Unix timestamp (seconds) to a formatted time string (e.g., "6:04 AM").
     */
    private String formatUnixTimestamp(long unixSeconds) {
        // Unix timestamps from OpenWeather are in seconds, so multiply by 1000 for milliseconds
        Date date = new Date(unixSeconds * 1000L);
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return sdf.format(date);
    }

    // --- Lifecycle method for saving data ---
    @Override
    protected void onPause() {
        super.onPause();

        // 1. Check if we have valid data to save
        if (currentCityName != null && !currentCityName.isEmpty() && !Double.isNaN(currentTemperature)) {

            dbManager.open(); // Open the database

            // 2. Try to find the location in the database
            Location existingLocation = dbManager.getLocationByCity(currentCityName);

            // Create a new Location object with current data
            Location newLocationData = new Location(currentCityName, currentCountryName, currentTemperature);

            long result = -1;

            if (existingLocation != null) {
                // Location exists -> UPDATE the temperature
                newLocationData.setId(existingLocation.getId()); // Set the ID of the existing record
                result = dbManager.updateLocation(newLocationData);

                if (result > 0) {
                    // You might remove this Toast in a final app
                    //Toast.makeText(this, "Updated " + currentCityName + " data.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to update " + currentCityName + " data.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Location does not exist -> INSERT a new record
                result = dbManager.insertLocation(newLocationData);

                if (result > 0) {
                    //Toast.makeText(this, "Saved " + currentCityName + " to history.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to save " + currentCityName + " to history.", Toast.LENGTH_SHORT).show();
                }
            }

            dbManager.close(); // Close the database
        }
    }
}