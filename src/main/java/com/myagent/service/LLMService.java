package com.myagent.service;

import com.myagent.config.ConfigLoader;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class LLMService {
    private static final Logger logger = LoggerFactory.getLogger(LLMService.class);
    private final ChatLanguageModel chatModel;

    public LLMService() {
        String apiKey = ConfigLoader.getDeepSeekApiKey();
        String baseUrl = ConfigLoader.getDeepSeekApiUrl();
        String modelName = ConfigLoader.getDeepSeekModel();

        logger.info("初始化DeepSeek模型: {} - {}", modelName, baseUrl);

        this.chatModel = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(0.7)
                .timeout(Duration.ofSeconds(60))
                .maxTokens(2000)
                .build();

        logger.info("DeepSeek模型初始化完成");
    }

    public String generateResponse(String prompt) {
        logger.info("生成LLM响应...");
        try {
            String response = chatModel.generate(prompt);
            logger.info("LLM响应生成完成");
            return response;
        } catch (Exception e) {
            logger.error("生成LLM响应时发生错误", e);
            throw new RuntimeException("生成LLM响应失败: " + e.getMessage(), e);
        }
    }

    public String generateResponseWithSystemMessage(String systemMessage, String userMessage) {
        String fullPrompt = systemMessage + "\n\n" + userMessage;
        return generateResponse(fullPrompt);
    }
}
