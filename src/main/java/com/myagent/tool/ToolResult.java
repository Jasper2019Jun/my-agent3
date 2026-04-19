package com.myagent.tool;

import java.util.HashMap;
import java.util.Map;

public class ToolResult {
    
    private final boolean success;
    private final String message;
    private final Map<String, Object> data;
    private final String errorCode;

    private ToolResult(Builder builder) {
        this.success = builder.success;
        this.message = builder.message;
        this.data = builder.data != null ? new HashMap<>(builder.data) : new HashMap<>();
        this.errorCode = builder.errorCode;
    }

    public static ToolResult success(Map<String, Object> data) {
        return new Builder()
                .success(true)
                .message("操作成功")
                .data(data)
                .build();
    }

    public static ToolResult success(String message, Map<String, Object> data) {
        return new Builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static ToolResult error(String message) {
        return new Builder()
                .success(false)
                .message(message)
                .build();
    }

    public static ToolResult error(String errorCode, String message) {
        return new Builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, Object> getData() {
        return new HashMap<>(data);
    }

    public Object getData(String key) {
        return data.get(key);
    }

    public String getErrorCode() {
        return errorCode;
    }

    public static class Builder {
        private boolean success;
        private String message;
        private Map<String, Object> data;
        private String errorCode;

        public Builder success(boolean success) {
            this.success = success;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder data(Map<String, Object> data) {
            this.data = data;
            return this;
        }

        public Builder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public ToolResult build() {
            return new ToolResult(this);
        }
    }
}
