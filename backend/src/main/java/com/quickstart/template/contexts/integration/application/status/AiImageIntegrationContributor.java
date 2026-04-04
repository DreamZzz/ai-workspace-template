package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiImageIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String aiImageProvider;
    private final String openAiApiKey;

    public AiImageIntegrationContributor(
            @Value("${app.ai.image.provider:disabled}") String aiImageProvider,
            @Value("${app.ai.openai.api-key:${APP_LLM_OPENAI_API_KEY:}}") String openAiApiKey
    ) {
        this.aiImageProvider = aiImageProvider;
        this.openAiApiKey = openAiApiKey;
    }

    @Override
    public int getOrder() {
        return 70;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean configured = "disabled".equalsIgnoreCase(aiImageProvider)
                || "mock".equalsIgnoreCase(aiImageProvider)
                || hasText(openAiApiKey);
        boolean healthy = configured;
        return descriptor(
                "ai-image",
                aiImageProvider,
                aiImageProvider,
                configured,
                healthy,
                "图片生成默认关闭，启用后请配置对应 provider。"
        );
    }
}
