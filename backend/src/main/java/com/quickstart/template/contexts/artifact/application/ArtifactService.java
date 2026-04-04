package com.quickstart.template.contexts.artifact.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.artifact.api.dto.ArtifactContentDTO;
import com.quickstart.template.contexts.artifact.api.dto.ArtifactDTO;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRegistry;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRequest;
import com.quickstart.template.contexts.artifact.application.storage.StoredArtifactPayload;
import com.quickstart.template.contexts.artifact.domain.Artifact;
import com.quickstart.template.contexts.artifact.infrastructure.persistence.ArtifactRepository;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ArtifactService {
    private final ArtifactRepository artifactRepository;
    private final WorkspaceService workspaceService;
    private final ArtifactStorageRegistry artifactStorageRegistry;

    public ArtifactService(
            ArtifactRepository artifactRepository,
            WorkspaceService workspaceService,
            ArtifactStorageRegistry artifactStorageRegistry
    ) {
        this.artifactRepository = artifactRepository;
        this.workspaceService = workspaceService;
        this.artifactStorageRegistry = artifactStorageRegistry;
    }

    @Transactional(readOnly = true)
    public List<ArtifactDTO> listArtifacts(User user) {
        Long workspaceId = workspaceService.getOrCreatePersonalWorkspace(user).getId();
        return artifactRepository.findAllByWorkspaceIdAndUserIdOrderByCreatedAtDesc(workspaceId, user.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ArtifactDTO> getArtifact(User user, Long artifactId) {
        return artifactRepository.findByIdAndUserId(artifactId, user.getId()).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ArtifactContentDTO> getArtifactContent(User user, Long artifactId) {
        return artifactRepository.findByIdAndUserId(artifactId, user.getId())
                .map(artifact -> {
                    ArtifactContentDTO dto = new ArtifactContentDTO();
                    dto.setArtifactId(artifact.getId());
                    dto.setName(artifact.getName());
                    dto.setArtifactType(artifact.getArtifactType());
                    dto.setStorageProvider(resolveStorageProviderName(artifact));
                    dto.setContentMode(resolveContentMode(artifact));
                    dto.setContent(artifactStorageRegistry.getProviderForArtifact(artifact).readArtifactContent(artifact));
                    return dto;
                });
    }

    @Transactional(readOnly = true)
    public List<ArtifactDTO> listArtifactsForRun(Long runId) {
        return artifactRepository.findAllByRunIdOrderByCreatedAtAsc(runId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public Artifact createGeneratedArtifact(
            WorkflowRun run,
            String name,
            String artifactType,
            String content
    ) {
        StoredArtifactPayload storedPayload = artifactStorageRegistry.getActiveProvider().storeGeneratedArtifact(
                new ArtifactStorageRequest(run, name, artifactType, content)
        );

        Artifact artifact = new Artifact();
        artifact.setWorkspace(run.getWorkspace());
        artifact.setUser(run.getOwner());
        artifact.setSession(run.getSession());
        artifact.setRun(run);
        artifact.setName(name);
        artifact.setArtifactType(artifactType);
        artifact.setStatus("READY");
        artifact.setStorageProvider(storedPayload.storageProvider());
        artifact.setContentMode(storedPayload.contentMode());
        artifact.setStorageKey(storedPayload.storageKey());
        artifact.setUrl(storedPayload.url());
        artifact.setContent(storedPayload.persistedContent());
        return artifactRepository.save(artifact);
    }

    public ArtifactDTO toDto(Artifact artifact) {
        ArtifactDTO dto = new ArtifactDTO();
        dto.setId(artifact.getId());
        dto.setWorkspaceId(artifact.getWorkspace().getId());
        dto.setSessionId(artifact.getSession() == null ? null : artifact.getSession().getId());
        dto.setRunId(artifact.getRun() == null ? null : artifact.getRun().getId());
        dto.setUserId(artifact.getUser().getId());
        dto.setName(artifact.getName());
        dto.setArtifactType(artifact.getArtifactType());
        dto.setStatus(artifact.getStatus());
        dto.setStorageProvider(resolveStorageProviderName(artifact));
        dto.setContentMode(resolveContentMode(artifact));
        dto.setStorageKey(artifact.getStorageKey());
        dto.setUrl(artifact.getUrl());
        dto.setContent(artifact.getContent());
        dto.setCreatedAt(artifact.getCreatedAt());
        dto.setUpdatedAt(artifact.getUpdatedAt());
        return dto;
    }

    private String resolveStorageProviderName(Artifact artifact) {
        if (artifact.getStorageProvider() != null && !artifact.getStorageProvider().isBlank()) {
            return artifact.getStorageProvider();
        }
        return artifactStorageRegistry.getProviderForArtifact(artifact).getProviderName();
    }

    private String resolveContentMode(Artifact artifact) {
        if (artifact.getContentMode() != null && !artifact.getContentMode().isBlank()) {
            return artifact.getContentMode();
        }
        return artifact.getStorageKey() == null || artifact.getStorageKey().isBlank() ? "INLINE" : "REFERENCE";
    }
}
