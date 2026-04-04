package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeRetrievalIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final KnowledgeRetrievalRegistry knowledgeRetrievalRegistry;
    private final String configuredProvider;

    public KnowledgeRetrievalIntegrationContributor(
            KnowledgeRetrievalRegistry knowledgeRetrievalRegistry,
            @Value("${app.knowledge.retrieval.provider:database}") String configuredProvider
    ) {
        this.knowledgeRetrievalRegistry = knowledgeRetrievalRegistry;
        this.configuredProvider = configuredProvider;
    }

    @Override
    public int getOrder() {
        return 50;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        String activeProvider = knowledgeRetrievalRegistry.getActiveProvider().getProviderName();
        boolean configured = "database".equalsIgnoreCase(configuredProvider)
                || activeProvider.equalsIgnoreCase(configuredProvider);
        String guidance;
        if ("database".equalsIgnoreCase(activeProvider) && !"database".equalsIgnoreCase(configuredProvider)) {
            guidance = "配置的知识检索 provider 当前不可用，运行时已回退到 database 检索。";
        } else if ("database".equalsIgnoreCase(activeProvider)) {
            guidance = "当前使用 database knowledge retrieval provider。";
        } else {
            guidance = "当前使用 " + activeProvider + " knowledge retrieval provider。";
        }
        return descriptor("knowledge-retrieval", activeProvider, activeProvider, configured, true, guidance);
    }
}
