package com.myagent.agent;

public enum IntentType {
    WEATHER_QUERY("weather_query", "查询天气"),
    CLOTHING_RECOMMENDATION("clothing_recommendation", "穿衣建议"),
    UNKNOWN("unknown", "未知意图");

    private final String code;
    private final String description;

    IntentType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static IntentType fromCode(String code) {
        for (IntentType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
