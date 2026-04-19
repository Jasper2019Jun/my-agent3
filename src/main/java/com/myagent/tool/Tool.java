package com.myagent.tool;

import java.util.Map;

public interface Tool {
    
    String getName();
    
    String getDescription();
    
    ToolDefinition getDefinition();
    
    ToolResult execute(ToolContext context, Map<String, Object> parameters);
    
    boolean validateParameters(Map<String, Object> parameters);
}
