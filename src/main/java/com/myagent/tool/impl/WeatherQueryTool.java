package com.myagent.tool.impl;

import com.myagent.model.WeatherData;
import com.myagent.service.WeatherService;
import com.myagent.tool.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class WeatherQueryTool implements Tool {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherQueryTool.class);
    private static final String TOOL_NAME = "weather_query";
    private static final String TOOL_DESCRIPTION = "查询指定城市的天气信息，包括温度、体感温度、湿度、风速、天气状况等。支持中英文城市名称，热门城市支持中文快速查询。";
    
    private final WeatherService weatherService;
    private final ToolDefinition definition;

    public WeatherQueryTool() {
        this.weatherService = new WeatherService();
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
                "要查询天气的城市名称，支持中文（如：北京、上海）和英文（如：Beijing、Shanghai）。热门城市支持中文快速查询。", 
                true, 
                "string"
        ));
        
        def.addParameter(new ToolParameter(
                "country", 
                "国家代码，用于区分同名城市，例如：'CN'表示中国，'US'表示美国。可选参数。", 
                false, 
                "string"
        ).defaultValue(null));
        
        return def;
    }

    @Override
    public boolean validateParameters(Map<String, Object> parameters) {
        if (parameters == null || !parameters.containsKey("city")) {
            return false;
        }
        
        Object cityObj = parameters.get("city");
        if (cityObj == null || cityObj.toString().trim().isEmpty()) {
            return false;
        }
        
        return true;
    }

    @Override
    public ToolResult execute(ToolContext context, Map<String, Object> parameters) {
        logger.info("执行天气查询工具，参数: {}", parameters);
        
        if (!validateParameters(parameters)) {
            logger.warn("参数验证失败");
            return ToolResult.error("INVALID_PARAMETERS", "缺少必需的参数：city（城市名称）");
        }
        
        String city = parameters.get("city").toString().trim();
        String country = parameters.containsKey("country") && parameters.get("country") != null 
                ? parameters.get("country").toString().trim() 
                : null;
        
        try {
            logger.info("查询城市: {}，国家: {}", city, country);
            
            WeatherData weatherData;
            if (country != null && !country.isEmpty()) {
                weatherData = weatherService.getWeatherByCityAndCountry(city, country);
            } else {
                weatherData = weatherService.getWeatherByCity(city);
            }
            
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("city", weatherData.getCity());
            resultData.put("country", weatherData.getCountry());
            resultData.put("temperature", weatherData.getTemperature());
            resultData.put("feelsLike", weatherData.getFeelsLike());
            resultData.put("humidity", weatherData.getHumidity());
            resultData.put("pressure", weatherData.getPressure());
            resultData.put("weatherMain", weatherData.getWeatherMain());
            resultData.put("weatherDescription", weatherData.getWeatherDescription());
            resultData.put("windSpeed", weatherData.getWindSpeed());
            resultData.put("visibility", weatherData.getVisibility());
            
            logger.info("天气查询成功: {} - {}°C", weatherData.getCity(), weatherData.getTemperature());
            
            return ToolResult.success("天气查询成功", resultData);
            
        } catch (Exception e) {
            logger.error("天气查询失败", e);
            return ToolResult.error("WEATHER_QUERY_FAILED", "查询天气失败: " + e.getMessage());
        }
    }
}
