package com.myagent.tool;

public class ToolParameter {
    
    private String name;
    private String description;
    private boolean required;
    private String type;
    private Object defaultValue;
    private String[] enumValues;

    public ToolParameter() {}

    public ToolParameter(String name, String description, boolean required, String type) {
        this.name = name;
        this.description = description;
        this.required = required;
        this.type = type;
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

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String[] getEnumValues() {
        return enumValues;
    }

    public void setEnumValues(String[] enumValues) {
        this.enumValues = enumValues;
    }

    public ToolParameter defaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    public ToolParameter enumValues(String... enumValues) {
        this.enumValues = enumValues;
        return this;
    }
}
