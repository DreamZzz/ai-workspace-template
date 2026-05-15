package com.quickstart.template.platform.prompt;

import java.util.List;

public class PromptTemplate {
    private final String id;
    private final String description;
    private final String systemTemplate;
    private final String userTemplate;
    private final List<String> variants;
    private final String defaultModel;
    private final Double defaultTemperature;
    private final Integer defaultMaxTokens;

    private PromptTemplate(Builder builder) {
        this.id = builder.id;
        this.description = builder.description;
        this.systemTemplate = builder.systemTemplate;
        this.userTemplate = builder.userTemplate;
        this.variants = builder.variants == null ? List.of() : List.copyOf(builder.variants);
        this.defaultModel = builder.defaultModel;
        this.defaultTemperature = builder.defaultTemperature;
        this.defaultMaxTokens = builder.defaultMaxTokens;
    }

    public static Builder builder(String id) {
        return new Builder().id(id);
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getSystemTemplate() {
        return systemTemplate;
    }

    public String getUserTemplate() {
        return userTemplate;
    }

    public List<String> getVariants() {
        return variants;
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

    public static class Builder {
        private String id;
        private String description;
        private String systemTemplate;
        private String userTemplate;
        private List<String> variants;
        private String defaultModel;
        private Double defaultTemperature;
        private Integer defaultMaxTokens;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder systemTemplate(String systemTemplate) {
            this.systemTemplate = systemTemplate;
            return this;
        }

        public Builder userTemplate(String userTemplate) {
            this.userTemplate = userTemplate;
            return this;
        }

        public Builder variants(List<String> variants) {
            this.variants = variants;
            return this;
        }

        public Builder defaultModel(String defaultModel) {
            this.defaultModel = defaultModel;
            return this;
        }

        public Builder defaultTemperature(Double defaultTemperature) {
            this.defaultTemperature = defaultTemperature;
            return this;
        }

        public Builder defaultMaxTokens(Integer defaultMaxTokens) {
            this.defaultMaxTokens = defaultMaxTokens;
            return this;
        }

        public PromptTemplate build() {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("PromptTemplate id is required");
            }
            return new PromptTemplate(this);
        }
    }
}
