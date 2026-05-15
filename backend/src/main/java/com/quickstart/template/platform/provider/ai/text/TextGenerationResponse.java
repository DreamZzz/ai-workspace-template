package com.quickstart.template.platform.provider.ai.text;

public class TextGenerationResponse {
    private final String text;
    private final String model;
    private final Integer tokensUsed;
    private final String finishReason;

    public TextGenerationResponse(String text, String model, Integer tokensUsed, String finishReason) {
        this.text = text;
        this.model = model;
        this.tokensUsed = tokensUsed;
        this.finishReason = finishReason;
    }

    public String getText() {
        return text;
    }

    public String getModel() {
        return model;
    }

    public Integer getTokensUsed() {
        return tokensUsed;
    }

    public String getFinishReason() {
        return finishReason;
    }
}
