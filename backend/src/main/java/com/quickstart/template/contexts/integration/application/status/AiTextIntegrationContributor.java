package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.platform.provider.ai.text.TextGenerationProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiTextIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String aiTextProvider;
    private final TextGenerationProvider provider;

    public AiTextIntegrationContributor(
            @Value("${app.ai.text.provider:mock}") String aiTextProvider,
            TextGenerationProvider provider
    ) {
        this.aiTextProvider = aiTextProvider;
        this.provider = provider;
    }

    @Override
    public int getOrder() {
        return 60;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean configured = provider.isConfigured();
        boolean healthy = provider.isHealthy();
        return descriptor(
                "ai-text",
                aiTextProvider,
                provider.name(),
                configured,
                healthy,
                "如需真实文本生成，请配置 OpenAI 兼容 API（app.ai.openai.api-key）。"
        );
    }
}
