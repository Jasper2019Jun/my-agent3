package com.myagent.agent;

import com.myagent.tool.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class ToolInvocationManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ToolInvocationManager.class);
    private final ToolRegistry toolRegistry;
    private final IntentAnalyzer intentAnalyzer;

    public ToolInvocationManager() {
        this.toolRegistry = ToolRegistry.getInstance();
        this.intentAnalyzer = new IntentAnalyzer();
    }

    public AgentResponse processUserInput(String userInput) {
        return processUserInput(userInput, new ToolContext());
    }

    public AgentResponse processUserInput(String userInput, ToolContext context) {
        logger.info("开始处理用户输入: {}", userInput);
        
        if (userInput == null || userInput.trim().isEmpty()) {
            return AgentResponse.error("请输入您的问题");
        }

        try {
            IntentResult intentResult = intentAnalyzer.analyze(userInput);
            
            if (intentResult.isUnknown()) {
                logger.warn("无法识别用户意图: {}", userInput);
                return handleUnknownIntent(intentResult);
            }

            String toolName = intentResult.getToolName();
            Map<String, Object> parameters = intentResult.getParameters();

            logger.info("准备调用工具: {}，参数: {}", toolName, parameters);

            Tool tool = toolRegistry.getTool(toolName);
            if (tool == null) {
                logger.error("工具不存在: {}", toolName);
                return AgentResponse.error("系统错误：找不到指定的工具");
            }

            if (!tool.validateParameters(parameters)) {
                logger.warn("参数验证失败: {}", parameters);
                return handleMissingParameters(tool, intentResult);
            }

            ToolResult toolResult = tool.execute(context, parameters);

            return buildAgentResponse(intentResult, toolResult);

        } catch (Exception e) {
            logger.error("处理用户输入时发生错误", e);
            return AgentResponse.error("处理您的请求时发生错误：" + e.getMessage());
        }
    }

    private AgentResponse handleUnknownIntent(IntentResult intentResult) {
        StringBuilder response = new StringBuilder();
        response.append("抱歉，我不太理解您的问题。\n\n");
        response.append("我可以帮您：\n");
        response.append("1. 查询天气情况（例如：帮我查查今天北京的天气）\n");
        response.append("2. 推荐穿衣建议（例如：我在北京，帮我看一下今天我该穿什么）\n\n");
        response.append("请告诉我您需要什么帮助？");

        return AgentResponse.builder()
                .success(false)
                .message(response.toString())
                .intentType(intentResult.getIntentType().getCode())
                .confidence(intentResult.getConfidence())
                .explanation(intentResult.getExplanation())
                .build();
    }

    private AgentResponse handleMissingParameters(Tool tool, IntentResult intentResult) {
        ToolDefinition definition = tool.getDefinition();
        
        StringBuilder response = new StringBuilder();
        response.append("请提供更多信息，我需要了解：\n");
        
        for (ToolParameter param : definition.getParameters()) {
            if (param.isRequired() && !intentResult.getParameters().containsKey(param.getName())) {
                response.append("- ").append(param.getDescription()).append("\n");
            }
        }
        
        return AgentResponse.builder()
                .success(false)
                .message(response.toString())
                .intentType(intentResult.getIntentType().getCode())
                .toolName(intentResult.getToolName())
                .parameters(intentResult.getParameters())
                .confidence(intentResult.getConfidence())
                .explanation(intentResult.getExplanation())
                .needsMoreInfo(true)
                .build();
    }

    private AgentResponse buildAgentResponse(IntentResult intentResult, ToolResult toolResult) {
        AgentResponse.Builder builder = AgentResponse.builder()
                .success(toolResult.isSuccess())
                .intentType(intentResult.getIntentType().getCode())
                .toolName(intentResult.getToolName())
                .parameters(intentResult.getParameters())
                .confidence(intentResult.getConfidence())
                .explanation(intentResult.getExplanation())
                .toolResult(toolResult);

        if (toolResult.isSuccess()) {
            String formattedMessage = formatToolResult(intentResult, toolResult);
            builder.message(formattedMessage);
        } else {
            builder.message("抱歉，处理您的请求时遇到问题：" + toolResult.getMessage());
            builder.errorCode(toolResult.getErrorCode());
        }

        return builder.build();
    }

    private String formatToolResult(IntentResult intentResult, ToolResult toolResult) {
        String intentType = intentResult.getIntentType().getCode();
        Map<String, Object> data = toolResult.getData();
        
        if (IntentType.WEATHER_QUERY.getCode().equals(intentType)) {
            return formatWeatherResult(data);
        } else if (IntentType.CLOTHING_RECOMMENDATION.getCode().equals(intentType)) {
            return formatClothingRecommendationResult(data);
        }
        
        return toolResult.getMessage();
    }

    private String formatWeatherResult(Map<String, Object> data) {
        StringBuilder sb = new StringBuilder();
        
        String city = getString(data, "city", "");
        String country = getString(data, "country", "");
        double temperature = getDouble(data, "temperature", 0);
        double feelsLike = getDouble(data, "feelsLike", 0);
        double humidity = getDouble(data, "humidity", 0);
        double windSpeed = getDouble(data, "windSpeed", 0);
        String weatherDescription = getString(data, "weatherDescription", "");
        int visibility = getInt(data, "visibility", 0);
        int pressure = getInt(data, "pressure", 0);

        sb.append("🌤️ **").append(city);
        if (!country.isEmpty()) {
            sb.append(", ").append(country);
        }
        sb.append(" 天气情况**\n\n");
        
        sb.append("📍 **当前天气**：").append(weatherDescription).append("\n");
        sb.append("🌡️ **温度**：").append(String.format("%.1f°C", temperature));
        if (Math.abs(temperature - feelsLike) > 2) {
            sb.append("（体感 ").append(String.format("%.1f°C", feelsLike)).append("）");
        }
        sb.append("\n");
        
        sb.append("💧 **湿度**：").append(String.format("%.0f%%", humidity)).append("\n");
        sb.append("💨 **风速**：").append(String.format("%.1f m/s", windSpeed)).append("\n");
        
        if (visibility > 0) {
            sb.append("👁️ **能见度**：").append(visibility).append(" m\n");
        }
        
        if (pressure > 0) {
            sb.append("🔬 **气压**：").append(pressure).append(" hPa\n");
        }

        return sb.toString();
    }

    private String formatClothingRecommendationResult(Map<String, Object> data) {
        StringBuilder sb = new StringBuilder();
        
        String city = getString(data, "city", "");
        String country = getString(data, "country", "");
        double temperature = getDouble(data, "temperature", 0);
        String weatherDescription = getString(data, "weatherDescription", "");
        String recommendation = getString(data, "recommendation", "");
        String style = getString(data, "style", "general");
        String scenario = getString(data, "scenario", "general");

        sb.append("👔 **穿衣建议**\n\n");
        
        sb.append("📍 **城市**：").append(city);
        if (!country.isEmpty()) {
            sb.append(", ").append(country);
        }
        sb.append("\n");
        
        sb.append("🌡️ **当前温度**：").append(String.format("%.1f°C", temperature)).append("\n");
        sb.append("🌤️ **天气状况**：").append(weatherDescription).append("\n");
        
        if (!"general".equals(style)) {
            sb.append("👗 **穿搭风格**：").append(getStyleName(style)).append("\n");
        }
        
        if (!"general".equals(scenario)) {
            sb.append("📍 **使用场景**：").append(getScenarioName(scenario)).append("\n");
        }
        
        sb.append("\n");
        sb.append(recommendation);

        return sb.toString();
    }

    private String getStyleName(String style) {
        switch (style) {
            case "casual": return "休闲风格";
            case "formal": return "正式风格";
            case "sport": return "运动风格";
            case "business": return "商务风格";
            default: return "通用风格";
        }
    }

    private String getScenarioName(String scenario) {
        switch (scenario) {
            case "work": return "上班";
            case "leisure": return "休闲";
            case "sport": return "运动";
            case "travel": return "旅行";
            default: return "通用场景";
        }
    }

    private String getString(Map<String, Object> data, String key, String defaultValue) {
        Object value = data.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private double getDouble(Map<String, Object> data, String key, double defaultValue) {
        Object value = data.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        } else if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private int getInt(Map<String, Object> data, String key, int defaultValue) {
        Object value = data.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        } else if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
}
