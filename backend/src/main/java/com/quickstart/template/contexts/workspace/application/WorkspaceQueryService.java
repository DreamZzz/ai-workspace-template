package com.quickstart.template.contexts.workspace.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workspace.api.dto.WorkspaceDTO;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceQueryService {
    private final WorkspaceProvisioningService workspaceProvisioningService;
    private final WorkspaceMapper workspaceMapper;

    public WorkspaceQueryService(
            WorkspaceProvisioningService workspaceProvisioningService,
            WorkspaceMapper workspaceMapper
    ) {
        this.workspaceProvisioningService = workspaceProvisioningService;
        this.workspaceMapper = workspaceMapper;
    }

    @Transactional
    public WorkspaceDTO getMyWorkspace(User user) {
        return workspaceMapper.toDto(workspaceProvisioningService.getOrCreatePersonalWorkspace(user));
    }

    public WorkspaceDTO toDto(Workspace workspace) {
        return workspaceMapper.toDto(workspace);
    }
}
