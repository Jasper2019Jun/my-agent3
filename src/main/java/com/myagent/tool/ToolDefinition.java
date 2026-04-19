package com.myagent.tool;

import java.util.ArrayList;
import java.util.List;

public class ToolDefinition {
    
    private String name;
    private String description;
    private List<ToolParameter> parameters = new ArrayList<>();

    public ToolDefinition() {}

    public ToolDefinition(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ToolParameter> getParameters() {
        return parameters;
    }

    public void setParameters(List<ToolParameter> parameters) {
        this.parameters = parameters;
    }

    public ToolDefinition addParameter(ToolParameter parameter) {
        this.parameters.add(parameter);
        return this;
    }

    public ToolDefinition addParameter(String name, String description, boolean required, String type) {
        return addParameter(new ToolParameter(name, description, required, type));
    }
}
