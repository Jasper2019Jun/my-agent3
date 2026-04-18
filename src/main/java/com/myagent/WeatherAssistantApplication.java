package com.myagent;

import com.myagent.config.ConfigLoader;
import com.myagent.model.WeatherData;
import com.myagent.service.ClothingRecommendationService;
import com.myagent.service.LLMService;
import com.myagent.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public class WeatherAssistantApplication {
    private static final Logger logger = LoggerFactory.getLogger(WeatherAssistantApplication.class);

    public static void main(String[] args) {
        System.out.println("================================================");
        System.out.println("      天气助手 - 智能穿衣推荐系统");
        System.out.println("================================================");
        System.out.println();

        try {
            WeatherService weatherService = new WeatherService();
            LLMService llmService = new LLMService();
            ClothingRecommendationService recommendationService = new ClothingRecommendationService(llmService);

            Scanner scanner = new Scanner(System.in);
            String city;

            if (args.length > 0) {
                city = args[0];
            } else {
                System.out.print("请输入城市名称（默认：北京）: ");
                city = scanner.nextLine().trim();
                if (city.isEmpty()) {
                    city = ConfigLoader.getDefaultCity();
                }
            }

            System.out.println();
            System.out.println("正在获取 " + city + " 的天气信息...");
            System.out.println();

            WeatherData weatherData = weatherService.getWeatherByCity(city);

            System.out.println("================================================");
            System.out.println("              当前天气信息");
            System.out.println("================================================");
            System.out.println(weatherData);
            System.out.println();

            System.out.println("================================================");
            System.out.println("              正在生成穿衣建议...");
            System.out.println("================================================");
            System.out.println();

            String recommendation = recommendationService.getClothingRecommendation(weatherData);

            System.out.println(recommendation);
            System.out.println();
            System.out.println("================================================");
            System.out.println("              感谢使用天气助手！");
            System.out.println("================================================");

        } catch (Exception e) {
            logger.error("应用程序运行时发生错误", e);
            System.err.println();
            System.err.println("================================================");
            System.err.println("              错误信息");
            System.err.println("================================================");
            System.err.println("错误: " + e.getMessage());
            System.err.println();
            
            if (e.getMessage() != null && e.getMessage().contains("OpenWeatherMap")) {
                System.err.println("提示：请确保您已在 config.properties 中配置了有效的 OpenWeatherMap API Key");
                System.err.println("您可以访问 https://openweathermap.org/api 注册免费账户获取 API Key");
            }
            
            if (e.getMessage() != null && e.getMessage().contains("DeepSeek")) {
                System.err.println("提示：请确保您已在 config.properties 中配置了有效的 DeepSeek API Key");
            }
            
            System.err.println("================================================");
            System.exit(1);
        }
    }
}
