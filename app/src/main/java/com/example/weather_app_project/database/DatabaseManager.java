package com.example.weather_app_project.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.weather_app_project.model.Location;

public class DatabaseManager {
    private SQLiteDatabase db;

    private LocationOpenHelper helper;

    public DatabaseManager(Context context) {
        helper = new LocationOpenHelper(context);
    }

    public void open() {
        db = helper.getWritableDatabase();
    }

    public long insertLocation(Location location) {
        ContentValues values = new ContentValues();
        values.put(LocationOpenHelper.COLUMN_CITY, location.getCity());
        values.put(LocationOpenHelper.COLUMN_COUNTRY, location.getCountry());
        values.put(LocationOpenHelper.COLUMN_TEMPERATURE, location.getTemperature());
        return db.insert(LocationOpenHelper.TABLE_NAME, null, values);
    }

    public long updateLocation(Location location) {
        ContentValues values = new ContentValues();
        values.put(LocationOpenHelper.COLUMN_CITY, location.getCity());
        values.put(LocationOpenHelper.COLUMN_COUNTRY, location.getCountry());
        values.put(LocationOpenHelper.COLUMN_TEMPERATURE, location.getTemperature());
        return db.update(LocationOpenHelper.TABLE_NAME, values,
                LocationOpenHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(location.getId())});
    }

    public long deleteLocation(long id) {
        return db.delete(LocationOpenHelper.TABLE_NAME,
                LocationOpenHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getLocationById(long id) {
        return db.query(LocationOpenHelper.TABLE_NAME, null,
                LocationOpenHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
    }

    public Cursor getAllLocations() {
        return db.query(LocationOpenHelper.TABLE_NAME, null, null, null, null, null, null);
    }

    public Location getLocationByCity(String city) {
        Cursor cursor = null;
        Location location = null;
        try {
            // SIMPLIFICATION: Only check for the city name
            String selection = LocationOpenHelper.COLUMN_CITY + " = ?";
            String[] selectionArgs = new String[]{city};

            cursor = db.query(
                    LocationOpenHelper.TABLE_NAME, // The table name
                    null,                          // The columns to return (null means all)
                    selection,                     // The columns for the WHERE clause (only city)
                    selectionArgs,                 // The values for the WHERE clause
                    null, null, null               // group by, having, order by
            );

            if (cursor != null && cursor.moveToFirst()) {
                // Get column indices
                int idIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_ID);
                int cityIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_CITY);
                int countryIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_COUNTRY);
                int tempIndex = cursor.getColumnIndex(LocationOpenHelper.COLUMN_TEMPERATURE);

                // Extract values (including ID, which is needed for update)
                long id = cursor.getLong(idIndex);
                String foundCity = cursor.getString(cityIndex);
                String foundCountry = cursor.getString(countryIndex);
                double temperature = cursor.getDouble(tempIndex);

                location = new Location(id, foundCity, foundCountry, temperature);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return location;
    }

    public long insertHistory(String city, double temperature) {
        ContentValues values = new ContentValues();
        values.put(LocationOpenHelper.HISTORY_COLUMN_CITY, city);
        values.put(LocationOpenHelper.HISTORY_COLUMN_TEMPERATURE, temperature);
        // Use current time in milliseconds as the historical timestamp
        values.put(LocationOpenHelper.HISTORY_COLUMN_DATE, System.currentTimeMillis());

        return db.insert(LocationOpenHelper.HISTORY_TABLE_NAME, null, values);
    }

    public Cursor getAllHistory() {
        // Order by date descending to show most recent first
        return db.query(LocationOpenHelper.HISTORY_TABLE_NAME,
                null, null, null, null, null,
                LocationOpenHelper.HISTORY_COLUMN_DATE + " DESC");
    }

    public Cursor getHistoryByCity(String city) {
        String selection = LocationOpenHelper.HISTORY_COLUMN_CITY + " = ?";
        String[] selectionArgs = new String[]{city};

        // Order by date descending to show most recent first
        return db.query(LocationOpenHelper.HISTORY_TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null, null,
                LocationOpenHelper.HISTORY_COLUMN_DATE + " DESC");
    }

    public void close() {
        db.close();
        helper.close();
    }




}
