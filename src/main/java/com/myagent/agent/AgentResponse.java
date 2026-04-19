package com.myagent.agent;

import com.myagent.tool.ToolResult;

import java.util.HashMap;
import java.util.Map;

public class AgentResponse {
    
    private boolean success;
    private String message;
    private String intentType;
    private String toolName;
    private Map<String, Object> parameters = new HashMap<>();
    private String confidence;
    private String explanation;
    private ToolResult toolResult;
    private String errorCode;
    private boolean needsMoreInfo;

    private AgentResponse(Builder builder) {
        this.success = builder.success;
        this.message = builder.message;
        this.intentType = builder.intentType;
        this.toolName = builder.toolName;
        this.parameters = builder.parameters != null ? new HashMap<>(builder.parameters) : new HashMap<>();
        this.confidence = builder.confidence;
        this.explanation = builder.explanation;
        this.toolResult = builder.toolResult;
        this.errorCode = builder.errorCode;
        this.needsMoreInfo = builder.needsMoreInfo;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static AgentResponse success(String message) {
        return builder()
                .success(true)
                .message(message)
                .build();
    }

    public static AgentResponse error(String message) {
        return builder()
                .success(false)
                .message(message)
                .build();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getIntentType() {
        return intentType;
    }

    public String getToolName() {
        return toolName;
    }

    public Map<String, Object> getParameters() {
        return new HashMap<>(parameters);
    }

    public String getConfidence() {
        return confidence;
    }

    public String getExplanation() {
        return explanation;
    }

    public ToolResult getToolResult() {
        return toolResult;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public boolean isNeedsMoreInfo() {
        return needsMoreInfo;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("success", success);
        map.put("message", message);
        map.put("intentType", intentType);
        map.put("toolName", toolName);
        map.put("parameters", parameters);
        map.put("confidence", confidence);
        map.put("explanation", explanation);
        map.put("errorCode", errorCode);
        map.put("needsMoreInfo", needsMoreInfo);
        
        if (toolResult != null) {
            Map<String, Object> toolResultMap = new HashMap<>();
            toolResultMap.put("success", toolResult.isSuccess());
            toolResultMap.put("message", toolResult.getMessage());
            toolResultMap.put("data", toolResult.getData());
            toolResultMap.put("errorCode", toolResult.getErrorCode());
            map.put("toolResult", toolResultMap);
        }
        
        return map;
    }

    public static class Builder {
        private boolean success;
        private String message;
        private String intentType;
        private String toolName;
        private Map<String, Object> parameters;
        private String confidence;
        private String explanation;
        private ToolResult toolResult;
        private String errorCode;
        private boolean needsMoreInfo;

        public Builder success(boolean success) {
            this.success = success;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder intentType(String intentType) {
            this.intentType = intentType;
            return this;
        }

        public Builder toolName(String toolName) {
            this.toolName = toolName;
            return this;
        }

        public Builder parameters(Map<String, Object> parameters) {
            this.parameters = parameters;
            return this;
        }

        public Builder confidence(String confidence) {
            this.confidence = confidence;
            return this;
        }

        public Builder explanation(String explanation) {
            this.explanation = explanation;
            return this;
        }

        public Builder toolResult(ToolResult toolResult) {
            this.toolResult = toolResult;
            return this;
        }

        public Builder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public Builder needsMoreInfo(boolean needsMoreInfo) {
            this.needsMoreInfo = needsMoreInfo;
            return this;
        }

        public AgentResponse build() {
            return new AgentResponse(this);
        }
    }
}
