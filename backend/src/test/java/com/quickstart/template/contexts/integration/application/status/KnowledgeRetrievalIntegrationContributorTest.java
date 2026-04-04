package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalProvider;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KnowledgeRetrievalIntegrationContributorTest {

    @Test
    @DisplayName("knowledge retrieval contributor should mark unavailable configured provider as fallback")
    void describe_ShouldReportDatabaseFallback() {
        KnowledgeRetrievalRegistry registry = mock(KnowledgeRetrievalRegistry.class);
        KnowledgeRetrievalProvider activeProvider = mock(KnowledgeRetrievalProvider.class);
        when(registry.getActiveProvider()).thenReturn(activeProvider);
        when(activeProvider.getProviderName()).thenReturn("database");

        KnowledgeRetrievalIntegrationContributor contributor = new KnowledgeRetrievalIntegrationContributor(
                registry,
                "pgvector"
        );

        IntegrationStatusDescriptor descriptor = contributor.describe();

        assertThat(descriptor.getCapability()).isEqualTo("knowledge-retrieval");
        assertThat(descriptor.getProviderName()).isEqualTo("database");
        assertThat(descriptor.isConfigured()).isFalse();
        assertThat(descriptor.isHealthy()).isTrue();
        assertThat(descriptor.getGuidance()).contains("已回退到 database");
    }
}
