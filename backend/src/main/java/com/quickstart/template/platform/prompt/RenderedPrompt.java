package com.quickstart.template.platform.prompt;

public class RenderedPrompt {
    private final String templateId;
    private final String systemPrompt;
    private final String userPrompt;
    private final String defaultModel;
    private final Double defaultTemperature;
    private final Integer defaultMaxTokens;
    private final int variantIndex;

    public RenderedPrompt(String templateId, String systemPrompt, String userPrompt,
                          String defaultModel, Double defaultTemperature, Integer defaultMaxTokens,
                          int variantIndex) {
        this.templateId = templateId;
        this.systemPrompt = systemPrompt;
        this.userPrompt = userPrompt;
        this.defaultModel = defaultModel;
        this.defaultTemperature = defaultTemperature;
        this.defaultMaxTokens = defaultMaxTokens;
        this.variantIndex = variantIndex;
    }

    public String getTemplateId() {
        return templateId;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public String getUserPrompt() {
        return userPrompt;
    }

    public String getDefaultModel() {
        return defaultModel;
    }

    public Double getDefaultTemperature() {
        return defaultTemperature;
    }

    public Integer getDefaultMaxTokens() {
        return defaultMaxTokens;
    }

    public int getVariantIndex() {
        return variantIndex;
    }
}
