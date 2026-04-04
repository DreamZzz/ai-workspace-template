package com.quickstart.template.contexts.knowledge.infrastructure.retrieval;

import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalProvider;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalResult;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeChunkRepository;
import org.springframework.stereotype.Component;

@Component
public class DatabaseKnowledgeRetrievalProvider implements KnowledgeRetrievalProvider {
    private final KnowledgeChunkRepository knowledgeChunkRepository;

    public DatabaseKnowledgeRetrievalProvider(KnowledgeChunkRepository knowledgeChunkRepository) {
        this.knowledgeChunkRepository = knowledgeChunkRepository;
    }

    @Override
    public String getProviderName() {
        return "database";
    }

    @Override
    public KnowledgeRetrievalResult search(Long workspaceId, String queryText, int limit) {
        return new KnowledgeRetrievalResult(
                getProviderName(),
                knowledgeChunkRepository.searchByWorkspaceAndKeyword(workspaceId, queryText).stream()
                        .limit(Math.max(limit, 1))
                        .toList()
        );
    }
}
