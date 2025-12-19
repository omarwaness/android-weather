package com.example.weather_app_project.helpers;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.weather_app_project.R;
import com.example.weather_app_project.model.Location;

public class LocationAdapter extends ArrayAdapter<Location> {
    public LocationAdapter(Context context, Location[] locations) {
        super(context, 0, locations);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        Location location = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_location, parent, false);
        }
        TextView tvCity = convertView.findViewById(R.id.row_city);
        TextView tvCountry = convertView.findViewById(R.id.row_country);
        TextView tvTemp = convertView.findViewById(R.id.row_temp);

        tvCity.setText(location.getCity());
        tvCountry.setText(location.getCountry());
        tvTemp.setText(location.getTemperature() + "°C");

        return convertView;
    }
}
