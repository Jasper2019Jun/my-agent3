package com.myagent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.agent.AgentResponse;
import com.myagent.agent.ToolInvocationManager;
import com.myagent.config.ConfigLoader;
import com.myagent.model.WeatherData;
import com.myagent.model.WeatherResponse;
import com.myagent.service.ClothingRecommendationService;
import com.myagent.service.LLMService;
import com.myagent.service.WeatherService;
import com.myagent.tool.ToolRegistry;
import com.myagent.tool.impl.ClothingRecommendationTool;
import com.myagent.tool.impl.WeatherQueryTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import spark.Request;
import spark.Response;

import java.util.HashMap;
import java.util.Map;

import static spark.Spark.*;

public class WeatherWebApplication {
    private static final Logger logger = LoggerFactory.getLogger(WeatherWebApplication.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static WeatherService weatherService;
    private static ClothingRecommendationService recommendationService;
    private static ToolInvocationManager toolInvocationManager;

    public static void main(String[] args) {
        initializeServices();
        configureServer();
        setupRoutes();
        logger.info("AI Agent天气助手Web应用已启动，请访问: http://localhost:4567");
    }

    private static void initializeServices() {
        logger.info("初始化服务...");
        
        // 初始化传统服务（保持向后兼容）
        weatherService = new WeatherService();
        LLMService llmService = new LLMService();
        recommendationService = new ClothingRecommendationService(llmService);
        
        // 初始化AI Agent工具系统
        logger.info("初始化AI Agent工具系统...");
        ToolRegistry toolRegistry = ToolRegistry.getInstance();
        
        // 注册天气查询工具
        toolRegistry.register(new WeatherQueryTool());
        logger.info("已注册工具: weather_query");
        
        // 注册穿衣建议工具
        toolRegistry.register(new ClothingRecommendationTool());
        logger.info("已注册工具: clothing_recommendation");
        
        // 初始化工具调用管理器
        toolInvocationManager = new ToolInvocationManager();
        logger.info("AI Agent工具系统初始化完成");
        
        logger.info("所有服务初始化完成");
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

        // 传统API端点（保持向后兼容）
        get("/api/weather", (req, res) -> handleWeatherRequest(req, res));
        post("/api/weather", (req, res) -> handleWeatherRequest(req, res));
        
        // AI Agent API端点
        // 处理自然语言输入的聊天端点
        post("/api/agent/chat", (req, res) -> handleAgentChatRequest(req, res));
        get("/api/agent/chat", (req, res) -> handleAgentChatRequest(req, res));
        
        // 获取可用工具列表的端点
        get("/api/agent/tools", (req, res) -> handleGetToolsRequest(req, res));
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

    /**
     * 处理AI Agent聊天请求
     * 支持自然语言输入，例如：
     * - "帮我查查今天北京的天气"
     * - "我在北京，帮我看一下今天我该穿什么？"
     */
    private static String handleAgentChatRequest(Request req, Response res) {
        res.type("application/json");
        
        try {
            String message = extractMessage(req);
            
            if (message == null || message.trim().isEmpty()) {
                res.status(400);
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "请输入您的问题");
                return toJson(errorResponse);
            }
            
            logger.info("处理AI Agent聊天请求，消息: {}", message);
            
            AgentResponse agentResponse = toolInvocationManager.processUserInput(message);
            
            logger.info("AI Agent聊天请求处理完成，成功: {}", agentResponse.isSuccess());
            
            return toJson(agentResponse.toMap());
            
        } catch (Exception e) {
            logger.error("处理AI Agent聊天请求时发生错误", e);
            res.status(500);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "处理您的请求时发生错误：" + e.getMessage());
            return toJson(errorResponse);
        }
    }

    /**
     * 处理获取可用工具列表的请求
     */
    private static String handleGetToolsRequest(Request req, Response res) {
        res.type("application/json");
        
        try {
            ToolRegistry toolRegistry = ToolRegistry.getInstance();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取工具列表成功");
            response.put("toolCount", toolRegistry.getToolNames().size());
            
            // 构建工具列表
            java.util.List<Map<String, Object>> toolsList = new java.util.ArrayList<>();
            for (com.myagent.tool.Tool tool : toolRegistry.getAllTools()) {
                Map<String, Object> toolInfo = new HashMap<>();
                toolInfo.put("name", tool.getName());
                toolInfo.put("description", tool.getDescription());
                
                // 添加参数信息
                com.myagent.tool.ToolDefinition definition = tool.getDefinition();
                java.util.List<Map<String, Object>> parametersList = new java.util.ArrayList<>();
                for (com.myagent.tool.ToolParameter param : definition.getParameters()) {
                    Map<String, Object> paramInfo = new HashMap<>();
                    paramInfo.put("name", param.getName());
                    paramInfo.put("description", param.getDescription());
                    paramInfo.put("required", param.isRequired());
                    paramInfo.put("type", param.getType());
                    paramInfo.put("defaultValue", param.getDefaultValue());
                    paramInfo.put("enumValues", param.getEnumValues());
                    parametersList.add(paramInfo);
                }
                toolInfo.put("parameters", parametersList);
                
                toolsList.add(toolInfo);
            }
            response.put("tools", toolsList);
            
            return toJson(response);
            
        } catch (Exception e) {
            logger.error("获取工具列表时发生错误", e);
            res.status(500);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取工具列表时发生错误：" + e.getMessage());
            return toJson(errorResponse);
        }
    }

    /**
     * 从请求中提取消息内容
     * 支持GET参数、POST表单和JSON请求体
     */
    private static String extractMessage(Request req) {
        // 尝试从GET参数获取
        String message = req.queryParams("message");
        if (message != null && !message.trim().isEmpty()) {
            return message.trim();
        }
        
        // 尝试从请求头获取
        message = req.headers("message");
        if (message != null && !message.trim().isEmpty()) {
            return message.trim();
        }
        
        // 尝试从请求体获取
        try {
            String body = req.body();
            if (body != null && !body.trim().isEmpty()) {
                // 尝试解析JSON
                try {
                    com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(body);
                    if (root.has("message")) {
                        message = root.path("message").asText();
                        if (message != null && !message.trim().isEmpty()) {
                            return message.trim();
                        }
                    }
                    // 如果没有message字段，尝试使用整个body作为文本
                    if (!root.isObject() && !root.isArray()) {
                        return body.trim();
                    }
                } catch (Exception e) {
                    // 不是JSON，直接使用body作为文本
                    return body.trim();
                }
            }
        } catch (Exception e) {
            logger.debug("从请求体提取消息时发生错误", e);
        }
        
        return null;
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
