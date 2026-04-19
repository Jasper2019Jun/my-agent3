package com.myagent.agent;

import java.util.HashMap;
import java.util.Map;

public class IntentResult {
    
    private IntentType intentType;
    private String toolName;
    private Map<String, Object> parameters = new HashMap<>();
    private String confidence;
    private String rawInput;
    private String explanation;

    public IntentResult() {}

    public IntentResult(IntentType intentType, String toolName, Map<String, Object> parameters) {
        this.intentType = intentType;
        this.toolName = toolName;
        this.parameters = parameters != null ? new HashMap<>(parameters) : new HashMap<>();
    }

    public IntentType getIntentType() {
        return intentType;
    }

    public void setIntentType(IntentType intentType) {
        this.intentType = intentType;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }

    public Map<String, Object> getParameters() {
        return new HashMap<>(parameters);
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters != null ? new HashMap<>(parameters) : new HashMap<>();
    }

    public Object getParameter(String key) {
        return parameters.get(key);
    }

    public void setParameter(String key, Object value) {
        this.parameters.put(key, value);
    }

    public String getConfidence() {
        return confidence;
    }

    public void setConfidence(String confidence) {
        this.confidence = confidence;
    }

    public String getRawInput() {
        return rawInput;
    }

    public void setRawInput(String rawInput) {
        this.rawInput = rawInput;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public boolean isUnknown() {
        return intentType == IntentType.UNKNOWN;
    }

    public boolean isWeatherQuery() {
        return intentType == IntentType.WEATHER_QUERY;
    }

    public boolean isClothingRecommendation() {
        return intentType == IntentType.CLOTHING_RECOMMENDATION;
    }
}
