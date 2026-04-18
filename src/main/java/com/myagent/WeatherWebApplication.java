package com.myagent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.config.ConfigLoader;
import com.myagent.model.WeatherData;
import com.myagent.model.WeatherResponse;
import com.myagent.service.ClothingRecommendationService;
import com.myagent.service.LLMService;
import com.myagent.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import spark.Request;
import spark.Response;

import static spark.Spark.*;

public class WeatherWebApplication {
    private static final Logger logger = LoggerFactory.getLogger(WeatherWebApplication.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static WeatherService weatherService;
    private static ClothingRecommendationService recommendationService;

    public static void main(String[] args) {
        initializeServices();
        configureServer();
        setupRoutes();
        logger.info("天气助手Web应用已启动，请访问: http://localhost:4567");
    }

    private static void initializeServices() {
        logger.info("初始化服务...");
        weatherService = new WeatherService();
        LLMService llmService = new LLMService();
        recommendationService = new ClothingRecommendationService(llmService);
        logger.info("服务初始化完成");
    }

    private static void configureServer() {
        port(4567);
        staticFileLocation("/public");
        before((req, res) -> {
            res.header("Access-Control-Allow-Origin", "*");
            res.header("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            res.header("Access-Control-Allow-Headers", "Content-Type");
        });
        options("/*", (req, res) -> {
            String accessControlRequestHeaders = req.headers("Access-Control-Request-Headers");
            if (accessControlRequestHeaders != null) {
                res.header("Access-Control-Allow-Headers", accessControlRequestHeaders);
            }
            String accessControlRequestMethod = req.headers("Access-Control-Request-Method");
            if (accessControlRequestMethod != null) {
                res.header("Access-Control-Allow-Methods", accessControlRequestMethod);
            }
            return "OK";
        });
    }

    private static void setupRoutes() {
        get("/", (req, res) -> {
            res.redirect("/index.html");
            return null;
        });

        get("/api/health", (req, res) -> {
            res.type("application/json");
            return objectMapper.writeValueAsString(WeatherResponse.error("服务运行正常"));
        });

        get("/api/weather", (req, res) -> handleWeatherRequest(req, res));
        post("/api/weather", (req, res) -> handleWeatherRequest(req, res));
    }

    private static String handleWeatherRequest(Request req, Response res) {
        res.type("application/json");
        String city = req.queryParams("city");

        if (city == null || city.trim().isEmpty()) {
            city = req.headers("city");
        }

        if (city == null || city.trim().isEmpty()) {
            try {
                WeatherRequest request = objectMapper.readValue(req.body(), WeatherRequest.class);
                city = request.getCity();
            } catch (Exception e) {
                city = ConfigLoader.getDefaultCity();
            }
        }

        if (city == null || city.trim().isEmpty()) {
            res.status(400);
            return toJson(WeatherResponse.error("请提供城市名称"));
        }

        city = city.trim();
        logger.info("处理天气查询请求，城市: {}", city);

        try {
            WeatherData weatherData = weatherService.getWeatherByCity(city);
            logger.info("获取天气数据成功: {} - {}°C", weatherData.getCity(), weatherData.getTemperature());

            String recommendation = recommendationService.getClothingRecommendation(weatherData);
            logger.info("生成穿衣建议成功");

            WeatherResponse response = WeatherResponse.success(weatherData, recommendation);
            return toJson(response);

        } catch (Exception e) {
            logger.error("处理天气请求时发生错误", e);
            res.status(500);
            return toJson(WeatherResponse.error("获取天气信息失败: " + e.getMessage()));
        }
    }

    private static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            logger.error("JSON序列化失败", e);
            return "{\"success\":false,\"message\":\"内部错误\"}";
        }
    }

    public static class WeatherRequest {
        private String city;

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }
    }
}
