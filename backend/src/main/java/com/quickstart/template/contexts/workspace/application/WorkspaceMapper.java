package com.quickstart.template.contexts.workspace.application;

import com.quickstart.template.contexts.workspace.api.dto.WorkspaceDTO;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.stereotype.Component;

@Component
public class WorkspaceMapper {
    public WorkspaceDTO toDto(Workspace workspace) {
        return new WorkspaceDTO(
                workspace.getId(),
                workspace.getSlug(),
                workspace.getName(),
                workspace.getDescription(),
                workspace.isPersonal(),
                workspace.getOwner().getId(),
                workspace.getCreatedAt(),
                workspace.getUpdatedAt()
        );
    }
}
