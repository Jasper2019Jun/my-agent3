package com.myagent.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.service.LLMService;
import com.myagent.tool.Tool;
import com.myagent.tool.ToolDefinition;
import com.myagent.tool.ToolParameter;
import com.myagent.tool.ToolRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class IntentAnalyzer {
    
    private static final Logger logger = LoggerFactory.getLogger(IntentAnalyzer.class);
    private final LLMService llmService;
    private final ObjectMapper objectMapper;
    private final ToolRegistry toolRegistry;

    public IntentAnalyzer() {
        this.llmService = new LLMService();
        this.objectMapper = new ObjectMapper();
        this.toolRegistry = ToolRegistry.getInstance();
    }

    public IntentResult analyze(String userInput) {
        logger.info("开始分析用户输入: {}", userInput);
        
        if (userInput == null || userInput.trim().isEmpty()) {
            return createUnknownResult(userInput, "输入为空");
        }
        
        try {
            String systemPrompt = createSystemPrompt();
            String userPrompt = createUserPrompt(userInput);
            
            logger.debug("发送到LLM的请求，系统提示: {}, 用户提示: {}", systemPrompt, userPrompt);
            
            String llmResponse = llmService.generateResponseWithSystemMessage(systemPrompt, userPrompt);
            
            logger.debug("LLM响应: {}", llmResponse);
            
            return parseLLMResponse(llmResponse, userInput);
            
        } catch (Exception e) {
            logger.error("分析用户输入时发生错误", e);
            return createUnknownResult(userInput, "分析失败: " + e.getMessage());
        }
    }

    private String createSystemPrompt() {
        StringBuilder toolsInfo = new StringBuilder();
        Collection<Tool> tools = toolRegistry.getAllTools();
        
        if (tools.isEmpty()) {
            toolsInfo.append("当前没有可用的工具。");
        } else {
            for (Tool tool : tools) {
                ToolDefinition definition = tool.getDefinition();
                toolsInfo.append("【工具名称】：").append(definition.getName()).append("\n");
                toolsInfo.append("【工具描述】：").append(definition.getDescription()).append("\n");
                
                if (!definition.getParameters().isEmpty()) {
                    toolsInfo.append("【参数列表】：\n");
                    for (ToolParameter param : definition.getParameters()) {
                        toolsInfo.append("  - 参数名: ").append(param.getName()).append("\n");
                        toolsInfo.append("    描述: ").append(param.getDescription()).append("\n");
                        toolsInfo.append("    是否必需: ").append(param.isRequired() ? "是" : "否").append("\n");
                        toolsInfo.append("    类型: ").append(param.getType()).append("\n");
                        
                        if (param.getEnumValues() != null && param.getEnumValues().length > 0) {
                            toolsInfo.append("    可选值: ").append(String.join(", ", param.getEnumValues())).append("\n");
                        }
                        
                        if (param.getDefaultValue() != null) {
                            toolsInfo.append("    默认值: ").append(param.getDefaultValue()).append("\n");
                        }
                    }
                }
                toolsInfo.append("\n");
            }
        }
        
        return """
            你是一位专业的AI助手，负责分析用户的自然语言输入，识别用户的意图，并确定需要调用哪个工具以及传递哪些参数。
            
            以下是当前可用的工具列表及其详细信息：
            
            """ + toolsInfo.toString() + """
            
            请根据用户的输入，按照以下步骤进行分析：
            
            1. 理解用户的需求：仔细阅读用户输入，理解用户想要做什么。
            2. 识别意图：确定用户的意图属于以下哪种类型：
               - weather_query：用户想要查询天气信息
               - clothing_recommendation：用户想要获取穿衣建议
               - unknown：无法识别用户意图
            3. 确定工具：根据意图选择合适的工具。
            4. 提取参数：从用户输入中提取所需的参数值。
               - 对于城市名称（city参数），请提取用户提到的城市名称，支持中文和英文。
               - 对于国家代码（country参数），如果用户明确提到了国家，请提取，否则留空。
               - 对于风格（style）和场景（scenario）参数，如果用户提到了相关信息，请提取，否则使用默认值。
            
            请以JSON格式输出分析结果，格式如下：
            
            {
              "intentType": "意图类型（weather_query, clothing_recommendation, unknown）",
              "toolName": "要调用的工具名称（如果意图是unknown，则留空）",
              "parameters": {
                "参数名1": "参数值1",
                "参数名2": "参数值2"
              },
              "confidence": "置信度（high, medium, low）",
              "explanation": "简短的解释，说明为什么识别为这个意图以及如何提取的参数"
            }
            
            重要提示：
            1. 只输出JSON格式的结果，不要添加任何其他文本。
            2. 如果无法识别用户意图，请将intentType设为unknown，toolName留空，parameters为空对象。
            3. 对于城市名称，如果用户输入中包含多个城市，请只提取最相关的一个。
            4. 如果用户输入中没有明确提到城市名称，但上下文暗示了某个城市（如"我在北京"），请提取该城市。
            
            示例输入和输出：
            
            输入1："帮我查查今天北京的天气"
            输出：
            {
              "intentType": "weather_query",
              "toolName": "weather_query",
              "parameters": {
                "city": "北京"
              },
              "confidence": "high",
              "explanation": "用户明确要求查询北京的天气，意图明确，参数提取正确。"
            }
            
            输入2："我在北京，帮我看一下今天我该穿什么？"
            输出：
            {
              "intentType": "clothing_recommendation",
              "toolName": "clothing_recommendation",
              "parameters": {
                "city": "北京"
              },
              "confidence": "high",
              "explanation": "用户询问穿衣建议，并且提到了在北京，意图明确，参数提取正确。"
            }
            
            输入3："今天天气怎么样？"
            输出：
            {
              "intentType": "weather_query",
              "toolName": "weather_query",
              "parameters": {},
              "confidence": "medium",
              "explanation": "用户询问天气，但没有提到具体城市，需要进一步确认。"
            }
            
            输入4："帮我推荐一套休闲风格的衣服"
            输出：
            {
              "intentType": "clothing_recommendation",
              "toolName": "clothing_recommendation",
              "parameters": {
                "style": "casual"
              },
              "confidence": "medium",
              "explanation": "用户要求推荐休闲风格的衣服，但没有提到城市和天气情况，需要进一步确认。"
            }
            """;
    }

    private String createUserPrompt(String userInput) {
        return "请分析以下用户输入，识别用户意图并提取参数：\n\n" + userInput;
    }

    private IntentResult parseLLMResponse(String llmResponse, String rawInput) {
        try {
            String jsonString = extractJsonFromResponse(llmResponse);
            
            if (jsonString == null || jsonString.isEmpty()) {
                logger.warn("无法从LLM响应中提取JSON");
                return createUnknownResult(rawInput, "无法解析LLM响应");
            }
            
            JsonNode root = objectMapper.readTree(jsonString);
            
            IntentResult result = new IntentResult();
            result.setRawInput(rawInput);
            
            String intentTypeStr = root.path("intentType").asText("unknown");
            IntentType intentType = IntentType.fromCode(intentTypeStr);
            result.setIntentType(intentType);
            
            result.setToolName(root.path("toolName").asText(""));
            result.setConfidence(root.path("confidence").asText("medium"));
            result.setExplanation(root.path("explanation").asText(""));
            
            JsonNode parametersNode = root.path("parameters");
            if (parametersNode.isObject()) {
                Map<String, Object> parameters = new HashMap<>();
                Iterator<Map.Entry<String, JsonNode>> fields = parametersNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    String key = entry.getKey();
                    JsonNode value = entry.getValue();
                    
                    if (value.isTextual()) {
                        parameters.put(key, value.asText());
                    } else if (value.isInt()) {
                        parameters.put(key, value.asInt());
                    } else if (value.isDouble()) {
                        parameters.put(key, value.asDouble());
                    } else if (value.isBoolean()) {
                        parameters.put(key, value.asBoolean());
                    } else if (value.isNull()) {
                        parameters.put(key, null);
                    }
                }
                result.setParameters(parameters);
            }
            
            logger.info("意图分析结果: 类型={}, 工具={}, 参数={}, 置信度={}", 
                    result.getIntentType(), result.getToolName(), 
                    result.getParameters(), result.getConfidence());
            
            return result;
            
        } catch (Exception e) {
            logger.error("解析LLM响应时发生错误", e);
            return createUnknownResult(rawInput, "解析响应失败: " + e.getMessage());
        }
    }

    private String extractJsonFromResponse(String response) {
        if (response == null) {
            return null;
        }
        
        response = response.trim();
        
        int jsonStart = response.indexOf('{');
        int jsonEnd = response.lastIndexOf('}');
        
        if (jsonStart != -1 && jsonEnd != -1 && jsonEnd > jsonStart) {
            return response.substring(jsonStart, jsonEnd + 1);
        }
        
        return null;
    }

    private IntentResult createUnknownResult(String rawInput, String explanation) {
        IntentResult result = new IntentResult();
        result.setIntentType(IntentType.UNKNOWN);
        result.setToolName("");
        result.setParameters(new HashMap<>());
        result.setConfidence("low");
        result.setRawInput(rawInput);
        result.setExplanation(explanation);
        return result;
    }
}
