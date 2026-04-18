package com.myagent.model;

public class WeatherResponse {
    private boolean success;
    private String message;
    private WeatherData weatherData;
    private String clothingRecommendation;
    private long timestamp;

    public WeatherResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public static WeatherResponse success(WeatherData weatherData, String clothingRecommendation) {
        WeatherResponse response = new WeatherResponse();
        response.setSuccess(true);
        response.setMessage("成功获取天气信息和穿衣建议");
        response.setWeatherData(weatherData);
        response.setClothingRecommendation(clothingRecommendation);
        return response;
    }

    public static WeatherResponse error(String message) {
        WeatherResponse response = new WeatherResponse();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public WeatherData getWeatherData() {
        return weatherData;
    }

    public void setWeatherData(WeatherData weatherData) {
        this.weatherData = weatherData;
    }

    public String getClothingRecommendation() {
        return clothingRecommendation;
    }

    public void setClothingRecommendation(String clothingRecommendation) {
        this.clothingRecommendation = clothingRecommendation;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
