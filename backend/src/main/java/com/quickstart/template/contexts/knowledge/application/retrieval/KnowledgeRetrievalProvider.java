package com.quickstart.template.contexts.knowledge.application.retrieval;

public interface KnowledgeRetrievalProvider {
    String getProviderName();

    KnowledgeRetrievalResult search(Long workspaceId, String queryText, int limit);
}
