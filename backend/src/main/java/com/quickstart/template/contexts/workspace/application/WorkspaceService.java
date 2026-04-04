package com.quickstart.template.contexts.workspace.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workspace.api.dto.WorkspaceDTO;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceService {
    private final WorkspaceProvisioningService workspaceProvisioningService;
    private final WorkspaceQueryService workspaceQueryService;

    public WorkspaceService(
            WorkspaceProvisioningService workspaceProvisioningService,
            WorkspaceQueryService workspaceQueryService
    ) {
        this.workspaceProvisioningService = workspaceProvisioningService;
        this.workspaceQueryService = workspaceQueryService;
    }

    public Workspace getOrCreatePersonalWorkspace(User user) {
        return workspaceProvisioningService.getOrCreatePersonalWorkspace(user);
    }

    public WorkspaceDTO toDto(Workspace workspace) {
        return workspaceQueryService.toDto(workspace);
    }
}
