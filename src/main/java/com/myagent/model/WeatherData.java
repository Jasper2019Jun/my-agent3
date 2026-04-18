package com.myagent.model;

public class WeatherData {
    private String city;
    private String country;
    private double temperature;
    private double feelsLike;
    private double humidity;
    private double windSpeed;
    private String weatherDescription;
    private String weatherMain;
    private int pressure;
    private int visibility;

    public WeatherData() {}

    public WeatherData(String city, String country, double temperature, double feelsLike,
                       double humidity, double windSpeed, String weatherDescription,
                       String weatherMain, int pressure, int visibility) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.weatherDescription = weatherDescription;
        this.weatherMain = weatherMain;
        this.pressure = pressure;
        this.visibility = visibility;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public void setFeelsLike(double feelsLike) {
        this.feelsLike = feelsLike;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public void setWeatherDescription(String weatherDescription) {
        this.weatherDescription = weatherDescription;
    }

    public String getWeatherMain() {
        return weatherMain;
    }

    public void setWeatherMain(String weatherMain) {
        this.weatherMain = weatherMain;
    }

    public int getPressure() {
        return pressure;
    }

    public void setPressure(int pressure) {
        this.pressure = pressure;
    }

    public int getVisibility() {
        return visibility;
    }

    public void setVisibility(int visibility) {
        this.visibility = visibility;
    }

    @Override
    public String toString() {
        return String.format(
                "城市: %s, %s%n" +
                "天气: %s (%s)%n" +
                "温度: %.1f°C (体感温度: %.1f°C)%n" +
                "湿度: %.0f%%%n" +
                "风速: %.1f m/s%n" +
                "气压: %d hPa%n" +
                "能见度: %d m",
                city, country,
                weatherDescription, weatherMain,
                temperature, feelsLike,
                humidity, windSpeed,
                pressure, visibility
        );
    }
}
