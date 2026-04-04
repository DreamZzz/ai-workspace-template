package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiTextIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String aiTextProvider;
    private final String openAiApiKey;

    public AiTextIntegrationContributor(
            @Value("${app.ai.text.provider:mock}") String aiTextProvider,
            @Value("${app.ai.openai.api-key:${APP_LLM_OPENAI_API_KEY:}}") String openAiApiKey
    ) {
        this.aiTextProvider = aiTextProvider;
        this.openAiApiKey = openAiApiKey;
    }

    @Override
    public int getOrder() {
        return 60;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean configured = "mock".equalsIgnoreCase(aiTextProvider) || hasText(openAiApiKey);
        boolean healthy = configured;
        return descriptor(
                "ai-text",
                aiTextProvider,
                aiTextProvider,
                configured,
                healthy,
                "如需真实文本生成，请配置 OpenAI 兼容 API。"
        );
    }
}
