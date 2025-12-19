package com.example.weather_app_project.helpers;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ForecastApiCall {

    private static final String URL_BASE = "https://api.openweathermap.org/data/2.5/forecast?q=";
    private static final String API_KEY = "e97841e0253ecb7100e6b07ce2c872b7";
    private static final String UNITS = "metric";

    private final String city;

    /**
     * Data structure to hold the aggregated summary for one day.
     */
    public static class DailyForecast {
        public String date;         // e.g., "Saturday" or "12/13"
        public String description;  // The most frequent weather description for the day
        public double rain;         // Total rain/snow accumulation for the day
        public double maxTemp;      // Maximum temperature recorded that day
        public double minTemp;      // Minimum temperature recorded that day
    }

    public ForecastApiCall(String city) {
        this.city = city;
    }

    /**
     * Calls the API and processes the 3-hour readings into 5 daily summaries.
     * @return An array of DailyForecast objects, or null if the call fails.
     */
    public DailyForecast[] getForecast() {
        try {
            String urlString = URL_BASE + city + "&appid=" + API_KEY + "&units=" + UNITS;
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            if (connection.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                return processForecastData(response.toString());
            } else {
                // API call failed
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Aggregates the 3-hour readings into 5 daily summaries.
     */
    private DailyForecast[] processForecastData(String jsonResponse) {
        try {
            JSONObject root = new JSONObject(jsonResponse);
            JSONArray list = root.getJSONArray("list");

            // Map to hold daily data: Key=Date (YYYY-MM-DD), Value=List of 3-hour readings
            Map<String, List<JSONObject>> dailyReadingsMap = new HashMap<>();

            // 1. Group 3-hour readings by day
            for (int i = 0; i < list.length(); i++) {
                JSONObject reading = list.getJSONObject(i);
                String dt_txt = reading.getString("dt_txt");
                String dateKey = dt_txt.substring(0, 10); // Extract YYYY-MM-DD

                dailyReadingsMap
                        .computeIfAbsent(dateKey, k -> new ArrayList<>())
                        .add(reading);
            }

            // 2. Aggregate data for the first 5 days
            List<DailyForecast> finalForecastList = new ArrayList<>();
            List<String> sortedKeys = new ArrayList<>(dailyReadingsMap.keySet());
            // Sort keys to ensure chronological order (important for map iteration)
            sortedKeys.sort(null);

            // Limit to the first 5 unique days
            for (int i = 0; i < sortedKeys.size() && i < 5; i++) {
                String dateKey = sortedKeys.get(i);
                List<JSONObject> dayReadings = dailyReadingsMap.get(dateKey);

                DailyForecast dailySummary = aggregateDay(dayReadings, dateKey);
                finalForecastList.add(dailySummary);
            }

            return finalForecastList.toArray(new DailyForecast[0]);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Processes all 3-hour readings for a single day to create the DailyForecast summary.
     */
    private DailyForecast aggregateDay(List<JSONObject> readings, String dateKey) throws Exception {
        double maxTemp = Double.MIN_VALUE;
        double minTemp = Double.MAX_VALUE;
        double totalRain = 0;

        // Use a map to count the frequency of each main weather description
        Map<String, Integer> descriptionCounts = new HashMap<>();

        for (JSONObject reading : readings) {
            JSONObject main = reading.getJSONObject("main");
            double currentMax = main.getDouble("temp_max");
            double currentMin = main.getDouble("temp_min");

            // Update Max/Min temps
            maxTemp = Math.max(maxTemp, currentMax);
            minTemp = Math.min(minTemp, currentMin);

            // Tally precipitation (rain and snow, assuming 3h blocks)
            if (reading.has("rain") && reading.getJSONObject("rain").has("3h")) {
                totalRain += reading.getJSONObject("rain").getDouble("3h");
            }
            if (reading.has("snow") && reading.getJSONObject("snow").has("3h")) {
                totalRain += reading.getJSONObject("snow").getDouble("3h");
            }

            // Tally main weather description
            String description = reading.getJSONArray("weather").getJSONObject(0).getString("description");
            descriptionCounts.put(description, descriptionCounts.getOrDefault(description, 0) + 1);
        }

        // Determine the most frequent description (the dominant weather for the day)
        String dominantDescription = "N/A";
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : descriptionCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                dominantDescription = entry.getKey();
            }
        }

        // Format the date key (e.g., "2025-12-13") into a user-friendly day name or date.
        String formattedDate = formatDate(dateKey);

        DailyForecast summary = new DailyForecast();
        summary.date = formattedDate;
        summary.description = dominantDescription.substring(0, 1).toUpperCase(Locale.getDefault()) + dominantDescription.substring(1);
        summary.rain = totalRain;
        summary.maxTemp = maxTemp;
        summary.minTemp = minTemp;

        return summary;
    }

    /**
     * Converts YYYY-MM-DD to a more readable format (Day Name or date).
     */
    private String formatDate(String dateKey) {
        try {
            // Get today's date for comparison
            SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String todayKey = dayFormat.format(new Date());

            if (dateKey.equals(todayKey)) {
                return "Today";
            } else {
                // If it's not today, format as Day Name (e.g., "Sunday")
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = inputFormat.parse(dateKey);
                SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE", Locale.getDefault()); // EEEE for full day name
                return outputFormat.format(date);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return dateKey; // Return the raw key if parsing fails
        }
    }
}