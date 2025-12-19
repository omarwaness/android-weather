package com.example.weather_app_project.helpers;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherApiCall {
    private final String apiKey = "e97841e0253ecb7100e6b07ce2c872b7";
    private final String baseUrl = "https://api.openweathermap.org/data/2.5/weather";
    private String city;

    public WeatherApiCall(String city) {
        this.city = city;
    }

    // Change return type from String to our custom WeatherData class
    public WeatherData getWeather() {
        // Using imperial for Fahrenheit, or use "metric" for Celsius
        String urlString = baseUrl + "?q=" + city + "&appid=" + apiKey + "&units=metric";
        StringBuilder result = new StringBuilder();

        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();

                // --- NEW: PARSE THE JSON ---
                return parseJson(result.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private WeatherData parseJson(String jsonString) {
        try {
            JSONObject root = new JSONObject(jsonString);

            // 1. Get "weather" array (it's an array because there can be multiple conditions)
            JSONArray weatherArray = root.getJSONArray("weather");
            JSONObject weatherObj = weatherArray.getJSONObject(0); // Get first item

            // 2. Get "main" object (temp, humidity, etc)
            JSONObject mainObj = root.getJSONObject("main");

            // 3. Get "wind" object
            JSONObject windObj = root.getJSONObject("wind");

            JSONObject sysObj = root.getJSONObject("sys");

            JSONObject rainObj = root.optJSONObject("rain");
            JSONObject snowObj = root.optJSONObject("snow");

            // 4. Create our result object
            WeatherData data = new WeatherData();

            // Extract the specific fields you asked for
            data.weatherMain = weatherObj.getString("main");           // weather.main
            data.description = weatherObj.getString("description");    // weather.description
            data.temperature = mainObj.getDouble("temp");              // main.temp
            data.pressure = mainObj.getInt("pressure");                // main.pressure
            data.humidity = mainObj.getInt("humidity");                // main.humidity
            data.windSpeed = windObj.getDouble("speed");               // wind.speed

            data.sunrise = sysObj.getLong("sunrise");                  // sys.sunrise (Unix timestamp)
            data.sunset = sysObj.getLong("sunset");

            data.city = root.getString("name");                         // name
            data.country = sysObj.getString("country");                 // sys.sunset (Unix timestamp)

            // Check for and extract rain/snow precipitation
            // Precipitation (rain) volume for the last 1 hour, in mm.
            data.rain1h = (rainObj != null && rainObj.has("1h")) ? rainObj.getDouble("1h") : 0.0;
            // Precipitation (snow) volume for the last 1 hour, in mm.
            data.snow1h = (snowObj != null && snowObj.has("1h")) ? snowObj.getDouble("1h") : 0.0;

            return data;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // A simple class to hold the specific data you want
    public static class WeatherData {
        public String city;
        public String country;
        public String weatherMain;
        public String description;
        public double temperature;
        public int pressure;
        public int humidity;
        public double windSpeed;
        public long sunrise;
        public long sunset;
        public double rain1h;
        public double snow1h;
    }
}