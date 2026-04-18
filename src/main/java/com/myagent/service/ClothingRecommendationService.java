package com.myagent.service;

import com.myagent.model.WeatherData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClothingRecommendationService {
    private static final Logger logger = LoggerFactory.getLogger(ClothingRecommendationService.class);
    private final LLMService llmService;

    public ClothingRecommendationService(LLMService llmService) {
        this.llmService = llmService;
    }

    public String getClothingRecommendation(WeatherData weatherData) {
        logger.info("为天气数据生成穿衣建议: {}", weatherData.getCity());
        
        String systemPrompt = createSystemPrompt();
        String userPrompt = createUserPrompt(weatherData);
        
        String recommendation = llmService.generateResponseWithSystemMessage(systemPrompt, userPrompt);
        
        logger.info("穿衣建议生成完成");
        return recommendation;
    }

    private String createSystemPrompt() {
        return """
            你是一位专业的穿搭顾问，擅长根据天气情况给出实用的穿衣建议。
            请根据以下规则给出建议：
            
            1. 考虑当前气温、体感温度、湿度、风速和天气状况
            2. 给出具体的穿衣建议，包括：
               - 上衣推荐（如：T恤、衬衫、毛衣、外套等）
               - 下装推荐（如：短裤、长裤、牛仔裤等）
               - 鞋子推荐
               - 配件推荐（如：帽子、围巾、雨伞等）
            3. 考虑不同场景（如：上班、休闲、运动等）
            4. 给出穿衣指数评分（1-10分，1分是最轻薄，10分是最保暖）
            5. 用中文回答，语气友好亲切，提供实用的建议
            
            请按照以下格式输出：
            【穿衣指数】：X/10
            【总体建议】：...
            【上衣推荐】：...
            【下装推荐】：...
            【鞋子推荐】：...
            【配件建议】：...
            【温馨提示】：...
            """;
    }

    private String createUserPrompt(WeatherData weatherData) {
        return String.format("""
            请根据以下天气数据，给出详细的穿衣建议：
            
            城市：%s, %s
            天气状况：%s (%s)
            当前气温：%.1f°C
            体感温度：%.1f°C
            湿度：%.0f%%
            风速：%.1f m/s
            气压：%d hPa
            能见度：%d m
            
            请给出详细的穿衣建议，考虑不同的穿搭风格和场景。
            """,
                weatherData.getCity(),
                weatherData.getCountry(),
                weatherData.getWeatherDescription(),
                weatherData.getWeatherMain(),
                weatherData.getTemperature(),
                weatherData.getFeelsLike(),
                weatherData.getHumidity(),
                weatherData.getWindSpeed(),
                weatherData.getPressure(),
                weatherData.getVisibility()
        );
    }
}
