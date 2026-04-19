package com.myagent.tool;

import java.util.HashMap;
import java.util.Map;

public class ToolContext {
    
    private final Map<String, Object> attributes = new HashMap<>();
    private String userId;
    private String sessionId;
    private long timestamp;

    public ToolContext() {
        this.timestamp = System.currentTimeMillis();
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    public Map<String, Object> getAttributes() {
        return new HashMap<>(attributes);
    }
}
