package com.quickstart.template.contexts.artifact.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.artifact.api.dto.ArtifactContentDTO;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageProvider;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRegistry;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRequest;
import com.quickstart.template.contexts.artifact.application.storage.StoredArtifactPayload;
import com.quickstart.template.contexts.artifact.domain.Artifact;
import com.quickstart.template.contexts.artifact.infrastructure.persistence.ArtifactRepository;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArtifactServiceTest {

    @Test
    @DisplayName("createGeneratedArtifact should persist provider-specific storage metadata")
    void createGeneratedArtifact_ShouldPersistProviderSpecificStorageMetadata() {
        ArtifactRepository artifactRepository = mock(ArtifactRepository.class);
        WorkspaceService workspaceService = mock(WorkspaceService.class);
        ArtifactStorageProvider localProvider = mock(ArtifactStorageProvider.class);
        when(localProvider.getProviderName()).thenReturn("local");
        when(localProvider.storeGeneratedArtifact(any(ArtifactStorageRequest.class)))
                .thenReturn(new StoredArtifactPayload("local", "INLINE", null, null, "artifact body"));
        ArtifactStorageRegistry registry = new ArtifactStorageRegistry(List.of(localProvider), "local");

        when(artifactRepository.save(any(Artifact.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArtifactService artifactService = new ArtifactService(artifactRepository, workspaceService, registry);
        WorkflowRun run = buildRun();

        Artifact artifact = artifactService.createGeneratedArtifact(run, "assistant-chat-result", "TEXT_RESPONSE", "artifact body");

        assertEquals("local", artifact.getStorageProvider());
        assertEquals("INLINE", artifact.getContentMode());
        assertEquals("artifact body", artifact.getContent());
        verify(artifactRepository).save(any(Artifact.class));
    }

    @Test
    @DisplayName("getArtifactContent should resolve content through the persisted provider")
    void getArtifactContent_ShouldResolveContentThroughPersistedProvider() {
        ArtifactRepository artifactRepository = mock(ArtifactRepository.class);
        WorkspaceService workspaceService = mock(WorkspaceService.class);
        ArtifactStorageProvider localProvider = mock(ArtifactStorageProvider.class);
        ArtifactStorageProvider ossProvider = mock(ArtifactStorageProvider.class);
        when(localProvider.getProviderName()).thenReturn("local");
        when(ossProvider.getProviderName()).thenReturn("oss");
        when(ossProvider.readArtifactContent(any(Artifact.class))).thenReturn("full remote artifact body");
        ArtifactStorageRegistry registry = new ArtifactStorageRegistry(List.of(localProvider, ossProvider), "local");

        ArtifactService artifactService = new ArtifactService(artifactRepository, workspaceService, registry);
        User user = buildUser();
        Artifact artifact = buildArtifact(user);
        artifact.setStorageProvider("oss");
        artifact.setContentMode("REFERENCE");
        artifact.setStorageKey("artifacts/2026/4/4/remote.txt");
        artifact.setContent("preview");

        when(artifactRepository.findByIdAndUserId(artifact.getId(), user.getId())).thenReturn(Optional.of(artifact));

        Optional<ArtifactContentDTO> result = artifactService.getArtifactContent(user, artifact.getId());

        assertTrue(result.isPresent());
        assertEquals("oss", result.get().getStorageProvider());
        assertEquals("REFERENCE", result.get().getContentMode());
        assertEquals("full remote artifact body", result.get().getContent());
        verify(ossProvider).readArtifactContent(artifact);
    }

    private WorkflowRun buildRun() {
        User owner = buildUser();

        Workspace workspace = new Workspace();
        workspace.setId(21L);
        workspace.setSlug("demo-workspace");
        workspace.setName("Demo Workspace");
        workspace.setOwner(owner);

        WorkspaceSession session = new WorkspaceSession();
        session.setId(31L);
        session.setWorkspace(workspace);
        session.setOwner(owner);
        session.setTitle("Artifact Session");
        session.setLastActivityAt(LocalDateTime.now());

        WorkflowRun run = new WorkflowRun();
        run.setId(41L);
        run.setOwner(owner);
        run.setWorkspace(workspace);
        run.setSession(session);
        run.setWorkflowType("assistant-chat");
        run.setStatus("RUNNING");
        return run;
    }

    private Artifact buildArtifact(User user) {
        Workspace workspace = new Workspace();
        workspace.setId(21L);
        workspace.setSlug("demo-workspace");
        workspace.setName("Demo Workspace");
        workspace.setOwner(user);

        Artifact artifact = new Artifact();
        artifact.setId(88L);
        artifact.setWorkspace(workspace);
        artifact.setUser(user);
        artifact.setName("artifact.txt");
        artifact.setArtifactType("TEXT_RESPONSE");
        artifact.setStatus("READY");
        return artifact;
    }

    private User buildUser() {
        User user = new User();
        user.setId(11L);
        user.setUsername("artifact-user");
        user.setEmail("artifact@example.com");
        user.setPassword("encoded-password");
        return user;
    }
}
