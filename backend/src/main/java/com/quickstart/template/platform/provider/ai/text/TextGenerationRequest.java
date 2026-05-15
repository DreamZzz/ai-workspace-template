package com.quickstart.template.platform.provider.ai.text;

import java.util.LinkedHashMap;
import java.util.Map;

public class TextGenerationRequest {
    private final String systemPrompt;
    private final String userPrompt;
    private final String model;
    private final Double temperature;
    private final Integer maxTokens;
    private final Map<String, Object> metadata;

    private TextGenerationRequest(Builder builder) {
        this.systemPrompt = builder.systemPrompt;
        this.userPrompt = builder.userPrompt;
        this.model = builder.model;
        this.temperature = builder.temperature;
        this.maxTokens = builder.maxTokens;
        this.metadata = builder.metadata == null ? Map.of() : Map.copyOf(builder.metadata);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public String getUserPrompt() {
        return userPrompt;
    }

    public String getModel() {
        return model;
    }

    public Double getTemperature() {
        return temperature;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public static class Builder {
        private String systemPrompt;
        private String userPrompt;
        private String model;
        private Double temperature;
        private Integer maxTokens;
        private Map<String, Object> metadata;

        public Builder systemPrompt(String systemPrompt) {
            this.systemPrompt = systemPrompt;
            return this;
        }

        public Builder userPrompt(String userPrompt) {
            this.userPrompt = userPrompt;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder maxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = metadata == null ? null : new LinkedHashMap<>(metadata);
            return this;
        }

        public TextGenerationRequest build() {
            return new TextGenerationRequest(this);
        }
    }
}
