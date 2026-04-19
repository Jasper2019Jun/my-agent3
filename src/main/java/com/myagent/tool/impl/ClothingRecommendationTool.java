package com.myagent.tool.impl;

import com.myagent.model.WeatherData;
import com.myagent.service.ClothingRecommendationService;
import com.myagent.service.LLMService;
import com.myagent.service.WeatherService;
import com.myagent.tool.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class ClothingRecommendationTool implements Tool {
    
    private static final Logger logger = LoggerFactory.getLogger(ClothingRecommendationTool.class);
    private static final String TOOL_NAME = "clothing_recommendation";
    private static final String TOOL_DESCRIPTION = "根据天气情况生成穿衣建议。可以直接提供城市名称查询天气后生成建议，也可以直接提供天气数据生成建议。建议包括穿衣指数、上衣推荐、下装推荐、鞋子推荐、配件建议等。";
    
    private final WeatherService weatherService;
    private final ClothingRecommendationService recommendationService;
    private final ToolDefinition definition;

    public ClothingRecommendationTool() {
        this.weatherService = new WeatherService();
        LLMService llmService = new LLMService();
        this.recommendationService = new ClothingRecommendationService(llmService);
        this.definition = createToolDefinition();
    }

    @Override
    public String getName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return TOOL_DESCRIPTION;
    }

    @Override
    public ToolDefinition getDefinition() {
        return definition;
    }

    private ToolDefinition createToolDefinition() {
        ToolDefinition def = new ToolDefinition(TOOL_NAME, TOOL_DESCRIPTION);
        
        def.addParameter(new ToolParameter(
                "city", 
                "城市名称，用于查询天气后生成穿衣建议。支持中文（如：北京、上海）和英文（如：Beijing、Shanghai）。如果已提供weatherData参数，则此参数可选。", 
                false, 
                "string"
        ).defaultValue(null));
        
        def.addParameter(new ToolParameter(
                "country", 
                "国家代码，用于区分同名城市，例如：'CN'表示中国，'US'表示美国。仅当提供city参数时有效。可选参数。", 
                false, 
                "string"
        ).defaultValue(null));
        
        def.addParameter(new ToolParameter(
                "style", 
                "穿搭风格偏好，可选值：casual（休闲）、formal（正式）、sport（运动）、business（商务）。可选参数，默认为通用风格。", 
                false, 
                "string"
        ).defaultValue("general").enumValues("general", "casual", "formal", "sport", "business"));
        
        def.addParameter(new ToolParameter(
                "scenario", 
                "使用场景，可选值：work（上班）、leisure（休闲）、sport（运动）、travel（旅行）。可选参数，默认为通用场景。", 
                false, 
                "string"
        ).defaultValue("general").enumValues("general", "work", "leisure", "sport", "travel"));
        
        return def;
    }

    @Override
    public boolean validateParameters(Map<String, Object> parameters) {
        if (parameters == null) {
            return false;
        }
        
        boolean hasCity = parameters.containsKey("city") && parameters.get("city") != null 
                && !parameters.get("city").toString().trim().isEmpty();
        
        return hasCity;
    }

    @Override
    public ToolResult execute(ToolContext context, Map<String, Object> parameters) {
        logger.info("执行穿衣建议工具，参数: {}", parameters);
        
        if (!validateParameters(parameters)) {
            logger.warn("参数验证失败");
            return ToolResult.error("INVALID_PARAMETERS", "缺少必需的参数：需要提供city（城市名称）");
        }
        
        try {
            WeatherData weatherData = getWeatherData(parameters);
            
            if (weatherData == null) {
                return ToolResult.error("WEATHER_DATA_MISSING", "无法获取天气数据，请检查城市名称是否正确");
            }
            
            String style = getOptionalParameter(parameters, "style", "general");
            String scenario = getOptionalParameter(parameters, "scenario", "general");
            
            logger.info("生成穿衣建议，城市: {}，风格: {}，场景: {}", 
                    weatherData.getCity(), style, scenario);
            
            String recommendation = recommendationService.getClothingRecommendation(weatherData);
            
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("city", weatherData.getCity());
            resultData.put("country", weatherData.getCountry());
            resultData.put("temperature", weatherData.getTemperature());
            resultData.put("feelsLike", weatherData.getFeelsLike());
            resultData.put("humidity", weatherData.getHumidity());
            resultData.put("weatherMain", weatherData.getWeatherMain());
            resultData.put("weatherDescription", weatherData.getWeatherDescription());
            resultData.put("windSpeed", weatherData.getWindSpeed());
            resultData.put("style", style);
            resultData.put("scenario", scenario);
            resultData.put("recommendation", recommendation);
            
            logger.info("穿衣建议生成成功，城市: {}", weatherData.getCity());
            
            return ToolResult.success("穿衣建议生成成功", resultData);
            
        } catch (Exception e) {
            logger.error("生成穿衣建议失败", e);
            return ToolResult.error("RECOMMENDATION_FAILED", "生成穿衣建议失败: " + e.getMessage());
        }
    }

    private WeatherData getWeatherData(Map<String, Object> parameters) {
        String city = parameters.containsKey("city") && parameters.get("city") != null 
                ? parameters.get("city").toString().trim() 
                : null;
        
        if (city == null || city.isEmpty()) {
            return null;
        }
        
        String country = parameters.containsKey("country") && parameters.get("country") != null 
                ? parameters.get("country").toString().trim() 
                : null;
        
        try {
            logger.info("通过城市名称获取天气数据: {}，国家: {}", city, country);
            
            if (country != null && !country.isEmpty()) {
                return weatherService.getWeatherByCityAndCountry(city, country);
            } else {
                return weatherService.getWeatherByCity(city);
            }
        } catch (Exception e) {
            logger.error("获取天气数据失败", e);
            throw e;
        }
    }

    private String getOptionalParameter(Map<String, Object> parameters, String key, String defaultValue) {
        if (parameters.containsKey(key) && parameters.get(key) != null) {
            String value = parameters.get(key).toString().trim();
            if (!value.isEmpty()) {
                return value;
            }
        }
        return defaultValue;
    }
}
