package com.myagent.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ToolRegistry {
    
    private static final Logger logger = LoggerFactory.getLogger(ToolRegistry.class);
    private static final ToolRegistry INSTANCE = new ToolRegistry();
    
    private final Map<String, Tool> tools = new ConcurrentHashMap<>();

    private ToolRegistry() {}

    public static ToolRegistry getInstance() {
        return INSTANCE;
    }

    public void register(Tool tool) {
        String toolName = tool.getName();
        tools.put(toolName, tool);
        logger.info("注册工具: {}", toolName);
    }

    public void unregister(String toolName) {
        if (tools.remove(toolName) != null) {
            logger.info("注销工具: {}", toolName);
        }
    }

    public Tool getTool(String toolName) {
        return tools.get(toolName);
    }

    public boolean hasTool(String toolName) {
        return tools.containsKey(toolName);
    }

    public Collection<Tool> getAllTools() {
        return tools.values();
    }

    public Collection<String> getToolNames() {
        return tools.keySet();
    }

    public void clear() {
        tools.clear();
        logger.info("已清除所有注册的工具");
    }
}
