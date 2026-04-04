package com.quickstart.template.contexts.workspace.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workspace.api.dto.WorkspaceDTO;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WorkspaceQueryServiceTest {

    @Test
    @DisplayName("getMyWorkspace should provision and map the personal workspace")
    void getMyWorkspace_ShouldMapProvisionedWorkspace() {
        WorkspaceProvisioningService provisioningService = mock(WorkspaceProvisioningService.class);
        WorkspaceQueryService service = new WorkspaceQueryService(provisioningService, new WorkspaceMapper());

        User user = new User();
        user.setId(1L);
        user.setUsername("demo");
        user.setPassword("encoded");
        user.setEmail("demo@example.com");

        Workspace workspace = new Workspace();
        workspace.setId(5L);
        workspace.setOwner(user);
        workspace.setSlug("demo-workspace");
        workspace.setName("Demo Workspace");
        workspace.setDescription("Default personal workspace");
        workspace.setPersonal(true);

        when(provisioningService.getOrCreatePersonalWorkspace(user)).thenReturn(workspace);

        WorkspaceDTO dto = service.getMyWorkspace(user);

        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.getSlug()).isEqualTo("demo-workspace");
        assertThat(dto.isPersonal()).isTrue();
        assertThat(dto.getOwnerId()).isEqualTo(1L);
    }
}
