package com.myagent.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.config.ConfigLoader;
import com.myagent.model.WeatherData;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WeatherService {
    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    private static final Map<String, String> CITY_NAME_MAP = new HashMap<>();
    
    static {
        CITY_NAME_MAP.put("北京", "Beijing");
        CITY_NAME_MAP.put("上海", "Shanghai");
        CITY_NAME_MAP.put("广州", "Guangzhou");
        CITY_NAME_MAP.put("深圳", "Shenzhen");
        CITY_NAME_MAP.put("杭州", "Hangzhou");
        CITY_NAME_MAP.put("南京", "Nanjing");
        CITY_NAME_MAP.put("成都", "Chengdu");
        CITY_NAME_MAP.put("重庆", "Chongqing");
        CITY_NAME_MAP.put("武汉", "Wuhan");
        CITY_NAME_MAP.put("西安", "Xi'an");
        CITY_NAME_MAP.put("天津", "Tianjin");
        CITY_NAME_MAP.put("苏州", "Suzhou");
        CITY_NAME_MAP.put("郑州", "Zhengzhou");
        CITY_NAME_MAP.put("长沙", "Changsha");
        CITY_NAME_MAP.put("东莞", "Dongguan");
        CITY_NAME_MAP.put("青岛", "Qingdao");
        CITY_NAME_MAP.put("沈阳", "Shenyang");
        CITY_NAME_MAP.put("宁波", "Ningbo");
        CITY_NAME_MAP.put("昆明", "Kunming");
        CITY_NAME_MAP.put("大连", "Dalian");
        CITY_NAME_MAP.put("厦门", "Xiamen");
        CITY_NAME_MAP.put("济南", "Jinan");
        CITY_NAME_MAP.put("哈尔滨", "Harbin");
        CITY_NAME_MAP.put("福州", "Fuzhou");
        CITY_NAME_MAP.put("长春", "Changchun");
        CITY_NAME_MAP.put("石家庄", "Shijiazhuang");
        CITY_NAME_MAP.put("合肥", "Hefei");
        CITY_NAME_MAP.put("南昌", "Nanchang");
        CITY_NAME_MAP.put("太原", "Taiyuan");
        CITY_NAME_MAP.put("南宁", "Nanning");
        CITY_NAME_MAP.put("贵阳", "Guiyang");
        CITY_NAME_MAP.put("海口", "Haikou");
        CITY_NAME_MAP.put("乌鲁木齐", "Urumqi");
        CITY_NAME_MAP.put("兰州", "Lanzhou");
        CITY_NAME_MAP.put("呼和浩特", "Hohhot");
        CITY_NAME_MAP.put("拉萨", "Lhasa");
        CITY_NAME_MAP.put("银川", "Yinchuan");
        CITY_NAME_MAP.put("西宁", "Xining");
        CITY_NAME_MAP.put("东京", "Tokyo");
        CITY_NAME_MAP.put("纽约", "New York");
        CITY_NAME_MAP.put("伦敦", "London");
        CITY_NAME_MAP.put("巴黎", "Paris");
        CITY_NAME_MAP.put("悉尼", "Sydney");
        CITY_NAME_MAP.put("新加坡", "Singapore");
        CITY_NAME_MAP.put("香港", "Hong Kong");
        CITY_NAME_MAP.put("澳门", "Macau");
        CITY_NAME_MAP.put("台北", "Taipei");
        CITY_NAME_MAP.put("首尔", "Seoul");
        CITY_NAME_MAP.put("曼谷", "Bangkok");
    }
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String apiUrl;

    public WeatherService() {
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        this.apiKey = ConfigLoader.getOpenWeatherMapApiKey();
        this.apiUrl = ConfigLoader.getOpenWeatherMapApiUrl();
    }

    public WeatherData getWeatherByCity(String city) {
        return getWeatherByCityAndCountry(city, null);
    }

    public WeatherData getWeatherByCityAndCountry(String city, String country) {
        String englishCity = translateCityName(city);
        String location = country != null && !country.isEmpty() 
                ? englishCity + "," + country 
                : englishCity;
        
        logger.info("获取天气数据: {} (翻译为: {})", city, englishCity);
        
        HttpUrl.Builder urlBuilder = HttpUrl.parse(apiUrl).newBuilder()
                .addQueryParameter("q", location)
                .addQueryParameter("appid", apiKey)
                .addQueryParameter("units", "metric")
                .addQueryParameter("lang", "zh_cn");
        
        String url = urlBuilder.build().toString();
        logger.debug("请求URL: {}", url.replace(apiKey, "***"));
        
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "";
                String errorMessage;
                
                if (response.code() == 404) {
                    errorMessage = String.format(
                        "未找到城市 \"%s\" 的天气信息。%n" +
                        "请尝试：%n" +
                        "1. 使用城市的英文名称（如 Beijing, Shanghai）%n" +
                        "2. 检查城市名称拼写是否正确%n" +
                        "3. 热门城市支持中文快速查询",
                        city
                    );
                } else if (response.code() == 401) {
                    errorMessage = "OpenWeatherMap API Key 无效，请检查配置。";
                } else if (response.code() == 429) {
                    errorMessage = "API调用次数过多，请稍后再试。";
                } else {
                    errorMessage = String.format("获取天气数据失败: %d - %s", 
                        response.code(), errorBody.isEmpty() ? response.message() : errorBody);
                }
                
                logger.error("天气API请求失败: code={}, message={}", response.code(), errorMessage);
                throw new RuntimeException(errorMessage);
            }

            String responseBody = response.body().string();
            return parseWeatherResponse(responseBody);
        } catch (IOException e) {
            logger.error("获取天气数据时发生错误", e);
            throw new RuntimeException("网络请求失败: " + e.getMessage(), e);
        }
    }
    
    private String translateCityName(String city) {
        if (city == null || city.isEmpty()) {
            return city;
        }
        
        String trimmedCity = city.trim();
        String englishCity = CITY_NAME_MAP.get(trimmedCity);
        
        if (englishCity != null) {
            return englishCity;
        }
        
        for (Map.Entry<String, String> entry : CITY_NAME_MAP.entrySet()) {
            if (trimmedCity.equalsIgnoreCase(entry.getValue())) {
                return entry.getValue();
            }
        }
        
        return trimmedCity;
    }

    private WeatherData parseWeatherResponse(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);
        
        WeatherData weatherData = new WeatherData();
        weatherData.setCity(root.path("name").asText());
        
        JsonNode sys = root.path("sys");
        weatherData.setCountry(sys.path("country").asText());
        
        JsonNode main = root.path("main");
        weatherData.setTemperature(main.path("temp").asDouble());
        weatherData.setFeelsLike(main.path("feels_like").asDouble());
        weatherData.setHumidity(main.path("humidity").asDouble());
        weatherData.setPressure(main.path("pressure").asInt());
        
        JsonNode weather = root.path("weather").get(0);
        weatherData.setWeatherMain(weather.path("main").asText());
        weatherData.setWeatherDescription(weather.path("description").asText());
        
        JsonNode wind = root.path("wind");
        weatherData.setWindSpeed(wind.path("speed").asDouble());
        
        weatherData.setVisibility(root.path("visibility").asInt());
        
        logger.info("天气数据解析完成: {} - {}°C", 
                weatherData.getCity(), weatherData.getTemperature());
        
        return weatherData;
    }
}
