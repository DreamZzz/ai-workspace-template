package com.quickstart.template.contexts.knowledge.application.ingest;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.knowledge.api.dto.CreateKnowledgeSourceRequestDTO;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeChunk;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeSource;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeChunkRepository;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeSourceRepository;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KnowledgeIngestServiceTest {

    @Test
    @DisplayName("ingestSource should persist chunks in order and mark source ready")
    void ingestSource_ShouldPersistChunksInOrderAndMarkSourceReady() {
        KnowledgeSourceRepository sourceRepository = mock(KnowledgeSourceRepository.class);
        KnowledgeChunkRepository chunkRepository = mock(KnowledgeChunkRepository.class);
        KnowledgeChunkingService chunkingService = new KnowledgeChunkingService();
        KnowledgeIngestService service = new KnowledgeIngestService(sourceRepository, chunkRepository, chunkingService);

        when(sourceRepository.save(any(KnowledgeSource.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(chunkRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        User user = new User();
        user.setId(5L);
        user.setUsername("knowledge-user");
        user.setEmail("knowledge@example.com");
        user.setPassword("encoded");

        Workspace workspace = new Workspace();
        workspace.setId(8L);
        workspace.setSlug("knowledge-workspace");
        workspace.setName("Knowledge Workspace");
        workspace.setOwner(user);

        CreateKnowledgeSourceRequestDTO request = new CreateKnowledgeSourceRequestDTO();
        request.setTitle("Platform Notes");
        request.setSourceType("text");
        request.setContent("第一段。\n\n第二段。");

        KnowledgeSource result = service.ingestSource(user, workspace, request);

        assertEquals("READY", result.getIngestStatus());
        assertEquals(2, result.getChunkCount());
        assertEquals("TEXT", result.getSourceType());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<KnowledgeChunk>> chunksCaptor = ArgumentCaptor.forClass(List.class);
        verify(chunkRepository).saveAll(chunksCaptor.capture());
        assertEquals(2, chunksCaptor.getValue().size());
        assertEquals(0, chunksCaptor.getValue().get(0).getChunkIndex());
        assertEquals("第一段。", chunksCaptor.getValue().get(0).getContent());
        assertEquals(1, chunksCaptor.getValue().get(1).getChunkIndex());
        assertEquals("第二段。", chunksCaptor.getValue().get(1).getContent());
        assertNotNull(chunksCaptor.getValue().get(0).getSource());
    }
}
