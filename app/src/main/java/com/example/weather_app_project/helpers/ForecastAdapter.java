package com.example.weather_app_project.helpers;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.weather_app_project.R;
import com.example.weather_app_project.helpers.ForecastApiCall.DailyForecast;

import java.util.Locale;

public class ForecastAdapter extends ArrayAdapter<DailyForecast> {

    public ForecastAdapter(Context context, DailyForecast[] forecasts) {
        super(context, 0, forecasts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        DailyForecast forecast = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_forecast, parent, false);
        }

        TextView tvDay = convertView.findViewById(R.id.text_view_day);
        TextView tvDescription = convertView.findViewById(R.id.text_view_description);
        TextView tvRain = convertView.findViewById(R.id.text_view_rain);
        TextView tvTempMaxMin = convertView.findViewById(R.id.text_view_temp_max_min);

        if (forecast != null) {
            // Day Name and Description
            tvDay.setText(forecast.date);
            tvDescription.setText(forecast.description);

            // Rain
            // Format rain to one decimal place, appending " mm"
            tvRain.setText(String.format(Locale.getDefault(), "%.1f mm", forecast.rain));

            // Max / Min Temperature
            int max = (int) Math.round(forecast.maxTemp);
            int min = (int) Math.round(forecast.minTemp);
            tvTempMaxMin.setText(String.format(Locale.getDefault(), "%d° / %d°", max, min));
        }

        return convertView;
    }
}
