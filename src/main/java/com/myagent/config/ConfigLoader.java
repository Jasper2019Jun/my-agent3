package com.myagent.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find config.properties");
            }
            properties.load(input);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to load configuration", ex);
        }
    }

    public static String getDeepSeekApiKey() {
        return getProperty("deepseek.api.key");
    }

    public static String getDeepSeekApiUrl() {
        return getProperty("deepseek.api.url");
    }

    public static String getDeepSeekModel() {
        return getProperty("deepseek.model");
    }

    public static String getOpenWeatherMapApiKey() {
        return getProperty("openweathermap.api.key");
    }

    public static String getOpenWeatherMapApiUrl() {
        return getProperty("openweathermap.api.url");
    }

    public static String getDefaultCity() {
        return getProperty("app.default.city");
    }

    public static String getDefaultCountry() {
        return getProperty("app.default.country");
    }

    private static String getProperty(String key) {
        String value = System.getenv(key.toUpperCase().replace('.', '_'));
        if (value != null && !value.isEmpty()) {
            return value;
        }
        value = properties.getProperty(key);
        if (value == null || value.isEmpty() || value.startsWith("your-")) {
            throw new RuntimeException("Configuration property '" + key + "' is not set. " +
                    "Please set it in config.properties or as environment variable.");
        }
        return value;
    }
}
