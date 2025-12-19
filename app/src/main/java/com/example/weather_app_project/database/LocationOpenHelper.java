package com.example.weather_app_project.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class LocationOpenHelper extends SQLiteOpenHelper {
    public static final int BASE_VERSION = 1;
    public static final String BASE_NAME = "locations.db";
    // locations table
    public static final String TABLE_NAME = "locations";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_CITY = "city";
    public static final String COLUMN_COUNTRY = "country";
    public static final String COLUMN_TEMPERATURE = "temperature";

    private static final String CREATE_TABLE_QUERY = "CREATE TABLE " + TABLE_NAME + "(" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_CITY + " TEXT, " +
            COLUMN_COUNTRY + " TEXT, " +
            COLUMN_TEMPERATURE + " REAL" +
            ");";

    // history table
    public static final String HISTORY_TABLE_NAME = "history";
    public static final String HISTORY_COLUMN_ID = "_id";
    public static final String HISTORY_COLUMN_CITY = "city";
    public static final String HISTORY_COLUMN_TEMPERATURE = "temperature";
    public static final String HISTORY_COLUMN_DATE = "date_saved"; // Unix timestamp (long/integer)
    private static final String CREATE_HISTORY_TABLE_QUERY = "CREATE TABLE " + HISTORY_TABLE_NAME + "(" +
            HISTORY_COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            HISTORY_COLUMN_CITY + " TEXT NOT NULL, " +
            HISTORY_COLUMN_TEMPERATURE + " REAL, " +
            HISTORY_COLUMN_DATE + " INTEGER" +
            ");";

    public LocationOpenHelper(Context context) {
        super(context, BASE_NAME, null, BASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_QUERY);
        db.execSQL(CREATE_HISTORY_TABLE_QUERY);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME + ";");
        db.execSQL("DROP TABLE IF EXISTS " + HISTORY_TABLE_NAME + ";");
        onCreate(db);
    }
}
