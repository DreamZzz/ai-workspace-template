package com.quickstart.template.contexts.knowledge.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.knowledge.api.dto.CreateKnowledgeSourceRequestDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeMatchDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryRequestDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryResponseDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeSourceDTO;
import com.quickstart.template.contexts.knowledge.application.ingest.KnowledgeIngestService;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalRegistry;
import com.quickstart.template.contexts.knowledge.application.retrieval.KnowledgeRetrievalResult;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeChunk;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeSource;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeSourceRepository;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KnowledgeService {
    private final WorkspaceService workspaceService;
    private final KnowledgeSourceRepository knowledgeSourceRepository;
    private final KnowledgeIngestService knowledgeIngestService;
    private final KnowledgeRetrievalRegistry knowledgeRetrievalRegistry;

    public KnowledgeService(
            WorkspaceService workspaceService,
            KnowledgeSourceRepository knowledgeSourceRepository,
            KnowledgeIngestService knowledgeIngestService,
            KnowledgeRetrievalRegistry knowledgeRetrievalRegistry
    ) {
        this.workspaceService = workspaceService;
        this.knowledgeSourceRepository = knowledgeSourceRepository;
        this.knowledgeIngestService = knowledgeIngestService;
        this.knowledgeRetrievalRegistry = knowledgeRetrievalRegistry;
    }

    @Transactional(readOnly = true)
    public List<KnowledgeSourceDTO> listSources(User user) {
        Long workspaceId = workspaceService.getOrCreatePersonalWorkspace(user).getId();
        return knowledgeSourceRepository.findAllByWorkspaceIdOrderByUpdatedAtDesc(workspaceId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public KnowledgeSourceDTO createSource(User user, CreateKnowledgeSourceRequestDTO request) {
        Workspace workspace = workspaceService.getOrCreatePersonalWorkspace(user);
        return toDto(knowledgeIngestService.ingestSource(user, workspace, request));
    }

    @Transactional(readOnly = true)
    public KnowledgeQueryResponseDTO query(User user, KnowledgeQueryRequestDTO request) {
        Workspace workspace = workspaceService.getOrCreatePersonalWorkspace(user);
        return query(workspace.getId(), request.getQuery());
    }

    @Transactional(readOnly = true)
    public KnowledgeQueryResponseDTO query(Long workspaceId, String queryText) {
        String normalizedQuery = queryText == null ? "" : queryText.trim();

        KnowledgeQueryResponseDTO response = new KnowledgeQueryResponseDTO();
        response.setQuery(normalizedQuery);

        if (normalizedQuery.isBlank()) {
            response.setAnswer("请输入一个问题或关键词，再执行知识检索。");
            response.setMatches(List.of());
            return response;
        }

        KnowledgeRetrievalResult retrieval = knowledgeRetrievalRegistry.getActiveProvider().search(
                workspaceId,
                normalizedQuery,
                5
        );

        List<KnowledgeMatchDTO> matches = retrieval.chunks().stream()
                .map(this::toMatchDto)
                .toList();
        response.setMatches(matches);

        if (matches.isEmpty()) {
            response.setAnswer("未检索到可用知识，请先导入资料或更换关键词。");
        } else {
            response.setAnswer("已根据知识库命中结果生成摘要，可继续在工作流中复用这些内容。");
        }

        return response;
    }

    public KnowledgeSourceDTO toDto(KnowledgeSource source) {
        KnowledgeSourceDTO dto = new KnowledgeSourceDTO();
        dto.setId(source.getId());
        dto.setWorkspaceId(source.getWorkspace().getId());
        dto.setUserId(source.getUser().getId());
        dto.setTitle(source.getTitle());
        dto.setSourceType(source.getSourceType());
        dto.setIngestStatus(source.getIngestStatus());
        dto.setChunkCount(source.getChunkCount());
        dto.setCreatedAt(source.getCreatedAt());
        dto.setUpdatedAt(source.getUpdatedAt());
        return dto;
    }

    private KnowledgeMatchDTO toMatchDto(KnowledgeChunk chunk) {
        KnowledgeMatchDTO dto = new KnowledgeMatchDTO();
        dto.setSourceId(chunk.getSource().getId());
        dto.setChunkId(chunk.getId());
        dto.setChunkIndex(chunk.getChunkIndex());
        dto.setTitle(chunk.getSource().getTitle());
        dto.setContent(chunk.getContent());
        return dto;
    }

}
