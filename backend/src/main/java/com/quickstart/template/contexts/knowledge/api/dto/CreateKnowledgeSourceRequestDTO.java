package com.quickstart.template.contexts.knowledge.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateKnowledgeSourceRequestDTO {
    @NotBlank
    @Size(max = 120)
    private String title;

    @Size(max = 32)
    private String sourceType = "TEXT";

    @NotBlank
    @Size(max = 8000)
    private String content;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
