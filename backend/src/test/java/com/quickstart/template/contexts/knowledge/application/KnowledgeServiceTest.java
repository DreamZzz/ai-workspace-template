package com.quickstart.template.contexts.knowledge.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.knowledge.api.dto.CreateKnowledgeSourceRequestDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryRequestDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryResponseDTO;
import com.quickstart.template.contexts.knowledge.application.ingest.KnowledgeIngestService;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalProvider;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalRegistry;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalResult;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeChunk;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeSource;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeSourceRepository;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KnowledgeServiceTest {

    @Test
    @DisplayName("createSource should delegate ingestion and map source dto")
    void createSource_ShouldDelegateIngestionAndMapSourceDto() {
        WorkspaceService workspaceService = mock(WorkspaceService.class);
        KnowledgeSourceRepository sourceRepository = mock(KnowledgeSourceRepository.class);
        KnowledgeIngestService ingestService = mock(KnowledgeIngestService.class);
        KnowledgeRetrievalProvider databaseProvider = mock(KnowledgeRetrievalProvider.class);
        when(databaseProvider.getProviderName()).thenReturn("database");
        KnowledgeRetrievalRegistry registry = new KnowledgeRetrievalRegistry(List.of(databaseProvider), "database");
        KnowledgeService service = new KnowledgeService(workspaceService, sourceRepository, ingestService, registry);

        User user = buildUser();
        Workspace workspace = buildWorkspace(user);
        when(workspaceService.getOrCreatePersonalWorkspace(user)).thenReturn(workspace);

        CreateKnowledgeSourceRequestDTO request = new CreateKnowledgeSourceRequestDTO();
        request.setTitle("Handbook");
        request.setContent("One\n\nTwo");

        KnowledgeSource source = new KnowledgeSource();
        source.setId(12L);
        source.setWorkspace(workspace);
        source.setUser(user);
        source.setTitle("Handbook");
        source.setSourceType("TEXT");
        source.setIngestStatus("READY");
        source.setChunkCount(2);

        when(ingestService.ingestSource(eq(user), eq(workspace), any(CreateKnowledgeSourceRequestDTO.class))).thenReturn(source);

        assertEquals(12L, service.createSource(user, request).getId());
        verify(ingestService).ingestSource(eq(user), eq(workspace), any(CreateKnowledgeSourceRequestDTO.class));
    }

    @Test
    @DisplayName("query should return empty guidance when query is blank")
    void query_ShouldReturnBlankGuidanceWhenQueryBlank() {
        WorkspaceService workspaceService = mock(WorkspaceService.class);
        KnowledgeSourceRepository sourceRepository = mock(KnowledgeSourceRepository.class);
        KnowledgeIngestService ingestService = mock(KnowledgeIngestService.class);
        KnowledgeRetrievalProvider databaseProvider = mock(KnowledgeRetrievalProvider.class);
        when(databaseProvider.getProviderName()).thenReturn("database");
        KnowledgeRetrievalRegistry registry = new KnowledgeRetrievalRegistry(List.of(databaseProvider), "database");
        KnowledgeService service = new KnowledgeService(workspaceService, sourceRepository, ingestService, registry);

        KnowledgeQueryResponseDTO response = service.query(1L, "   ");

        assertEquals("请输入一个问题或关键词，再执行知识检索。", response.getAnswer());
        assertTrue(response.getMatches().isEmpty());
    }

    @Test
    @DisplayName("query should use active retrieval provider and map matches")
    void query_ShouldUseActiveRetrievalProviderAndMapMatches() {
        WorkspaceService workspaceService = mock(WorkspaceService.class);
        KnowledgeSourceRepository sourceRepository = mock(KnowledgeSourceRepository.class);
        KnowledgeIngestService ingestService = mock(KnowledgeIngestService.class);
        KnowledgeRetrievalProvider databaseProvider = mock(KnowledgeRetrievalProvider.class);
        when(databaseProvider.getProviderName()).thenReturn("database");
        KnowledgeRetrievalRegistry registry = new KnowledgeRetrievalRegistry(List.of(databaseProvider), "pgvector");
        KnowledgeService service = new KnowledgeService(workspaceService, sourceRepository, ingestService, registry);

        KnowledgeSource source = new KnowledgeSource();
        source.setId(9L);
        source.setTitle("Platform Notes");

        KnowledgeChunk chunk = new KnowledgeChunk();
        chunk.setId(21L);
        chunk.setSource(source);
        chunk.setChunkIndex(0);
        chunk.setContent("The platform supports artifact and workflow providers.");

        when(databaseProvider.search(1L, "provider", 5))
                .thenReturn(new KnowledgeRetrievalResult("database", List.of(chunk)));

        KnowledgeQueryResponseDTO response = service.query(1L, "provider");

        assertEquals("已根据知识库命中结果生成摘要，可继续在工作流中复用这些内容。", response.getAnswer());
        assertEquals(1, response.getMatches().size());
        assertEquals(21L, response.getMatches().get(0).getChunkId());
        assertEquals("Platform Notes", response.getMatches().get(0).getTitle());
    }

    private User buildUser() {
        User user = new User();
        user.setId(7L);
        user.setUsername("knowledge-user");
        user.setEmail("knowledge@example.com");
        user.setPassword("encoded");
        return user;
    }

    private Workspace buildWorkspace(User user) {
        Workspace workspace = new Workspace();
        workspace.setId(1L);
        workspace.setSlug("knowledge");
        workspace.setName("Knowledge");
        workspace.setOwner(user);
        return workspace;
    }
}
