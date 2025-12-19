package com.example.weather_app_project.model;

public class Location {
    private long id;
    private String city;
    private String country;
    private double temperature;

    public Location(long id, String city, String country, double temperature) {
        this.id = id;
        this.city = city;
        this.country = country;
        this.temperature = temperature;
    }
    public Location(String city, String country, double temperature) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
    }

    public long getId() {
        return id;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setTemperature(int temperature) {
        this.temperature = temperature;
    }
}
