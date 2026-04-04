package com.quickstart.template.contexts.workspace.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import com.quickstart.template.contexts.workspace.infrastructure.persistence.WorkspaceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WorkspaceProvisioningServiceTest {

    @Test
    @DisplayName("getOrCreatePersonalWorkspace should create personal workspace when missing")
    void getOrCreatePersonalWorkspace_ShouldCreateWorkspace() {
        WorkspaceRepository repository = mock(WorkspaceRepository.class);
        WorkspaceProvisioningService service = new WorkspaceProvisioningService(
                repository,
                new WorkspaceSlugPolicy(),
                new WorkspaceNamingPolicy()
        );

        User user = buildUser();
        Workspace saved = new Workspace();
        saved.setId(3L);
        saved.setOwner(user);
        saved.setPersonal(true);
        saved.setSlug("demo-user-workspace");
        saved.setName("Demo User Workspace");

        when(repository.findByOwnerIdAndPersonalTrue(1L)).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Workspace.class))).thenReturn(saved);

        Workspace workspace = service.getOrCreatePersonalWorkspace(user);

        assertThat(workspace.getId()).isEqualTo(3L);
        verify(repository).saveAndFlush(any(Workspace.class));
    }

    @Test
    @DisplayName("getOrCreatePersonalWorkspace should recover from concurrent create race")
    void getOrCreatePersonalWorkspace_ShouldRecoverFromConcurrentCreate() {
        WorkspaceRepository repository = mock(WorkspaceRepository.class);
        WorkspaceProvisioningService service = new WorkspaceProvisioningService(
                repository,
                new WorkspaceSlugPolicy(),
                new WorkspaceNamingPolicy()
        );

        User user = buildUser();
        Workspace existing = new Workspace();
        existing.setId(9L);
        existing.setOwner(user);
        existing.setPersonal(true);
        existing.setSlug("demo-user-workspace");
        existing.setName("Demo User Workspace");

        when(repository.findByOwnerIdAndPersonalTrue(1L))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(repository.saveAndFlush(any(Workspace.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        Workspace workspace = service.getOrCreatePersonalWorkspace(user);

        assertThat(workspace.getId()).isEqualTo(9L);
        verify(repository, times(2)).findByOwnerIdAndPersonalTrue(1L);
    }

    private User buildUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("demo-user");
        user.setDisplayName("Demo User");
        user.setPassword("encoded");
        user.setEmail("demo@example.com");
        return user;
    }
}
