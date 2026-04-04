package com.quickstart.template.contexts.knowledge.application.ingest;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.knowledge.api.dto.CreateKnowledgeSourceRequestDTO;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeChunk;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeSource;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeChunkRepository;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeSourceRepository;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class KnowledgeIngestService {
    private final KnowledgeSourceRepository knowledgeSourceRepository;
    private final KnowledgeChunkRepository knowledgeChunkRepository;
    private final KnowledgeChunkingService knowledgeChunkingService;

    public KnowledgeIngestService(
            KnowledgeSourceRepository knowledgeSourceRepository,
            KnowledgeChunkRepository knowledgeChunkRepository,
            KnowledgeChunkingService knowledgeChunkingService
    ) {
        this.knowledgeSourceRepository = knowledgeSourceRepository;
        this.knowledgeChunkRepository = knowledgeChunkRepository;
        this.knowledgeChunkingService = knowledgeChunkingService;
    }

    @Transactional
    public KnowledgeSource ingestSource(User user, Workspace workspace, CreateKnowledgeSourceRequestDTO request) {
        KnowledgeSource source = new KnowledgeSource();
        source.setWorkspace(workspace);
        source.setUser(user);
        source.setTitle(request.getTitle().trim());
        source.setSourceType(normalizeSourceType(request.getSourceType()));
        source.setRawContent(request.getContent().trim());
        source.setIngestStatus("PROCESSING");
        KnowledgeSource savedSource = knowledgeSourceRepository.save(source);

        List<String> chunks = knowledgeChunkingService.splitIntoChunks(request.getContent());
        List<KnowledgeChunk> chunkEntities = new ArrayList<>();
        for (int index = 0; index < chunks.size(); index++) {
            KnowledgeChunk chunk = new KnowledgeChunk();
            chunk.setSource(savedSource);
            chunk.setChunkIndex(index);
            chunk.setContent(chunks.get(index));
            chunkEntities.add(chunk);
        }
        knowledgeChunkRepository.saveAll(chunkEntities);

        savedSource.setChunkCount(chunkEntities.size());
        savedSource.setIngestStatus("READY");
        return knowledgeSourceRepository.save(savedSource);
    }

    private String normalizeSourceType(String sourceType) {
        if (sourceType == null || sourceType.isBlank()) {
            return "TEXT";
        }
        return sourceType.trim().toUpperCase(Locale.ROOT);
    }
}
