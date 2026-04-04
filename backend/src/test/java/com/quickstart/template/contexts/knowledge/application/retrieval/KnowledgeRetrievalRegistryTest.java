package com.quickstart.template.contexts.knowledge.application.retrieval;

import com.quickstart.template.contexts.knowledge.domain.KnowledgeChunk;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class KnowledgeRetrievalRegistryTest {

    @Test
    @DisplayName("registry should resolve configured provider when present")
    void shouldResolveConfiguredProviderWhenPresent() {
        KnowledgeRetrievalProvider databaseProvider = new StubRetrievalProvider("database");
        KnowledgeRetrievalProvider pgvectorProvider = new StubRetrievalProvider("pgvector");

        KnowledgeRetrievalRegistry registry = new KnowledgeRetrievalRegistry(List.of(databaseProvider, pgvectorProvider), "pgvector");

        assertSame(pgvectorProvider, registry.getActiveProvider());
    }

    @Test
    @DisplayName("registry should fall back to database provider when configured provider is missing")
    void shouldFallBackToDatabaseProviderWhenConfiguredProviderMissing() {
        KnowledgeRetrievalProvider databaseProvider = new StubRetrievalProvider("database");

        KnowledgeRetrievalRegistry registry = new KnowledgeRetrievalRegistry(List.of(databaseProvider), "pgvector");

        assertSame(databaseProvider, registry.getActiveProvider());
        assertEquals("pgvector", registry.getSelectedProviderName());
    }

    private record StubRetrievalProvider(String providerName) implements KnowledgeRetrievalProvider {
        @Override
        public String getProviderName() {
            return providerName;
        }

        @Override
        public KnowledgeRetrievalResult search(Long workspaceId, String queryText, int limit) {
            return new KnowledgeRetrievalResult(providerName, List.<KnowledgeChunk>of());
        }
    }
}
