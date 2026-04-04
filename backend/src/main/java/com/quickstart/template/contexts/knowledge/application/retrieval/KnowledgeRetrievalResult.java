package com.quickstart.template.contexts.knowledge.application.retrieval;

import com.quickstart.template.contexts.knowledge.domain.KnowledgeChunk;

import java.util.List;

public record KnowledgeRetrievalResult(
        String providerName,
        List<KnowledgeChunk> chunks
) {
}
