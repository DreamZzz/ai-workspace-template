package com.quickstart.template.contexts.workspace.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import com.quickstart.template.contexts.workspace.infrastructure.persistence.WorkspaceRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceProvisioningService {
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceSlugPolicy workspaceSlugPolicy;
    private final WorkspaceNamingPolicy workspaceNamingPolicy;

    public WorkspaceProvisioningService(
            WorkspaceRepository workspaceRepository,
            WorkspaceSlugPolicy workspaceSlugPolicy,
            WorkspaceNamingPolicy workspaceNamingPolicy
    ) {
        this.workspaceRepository = workspaceRepository;
        this.workspaceSlugPolicy = workspaceSlugPolicy;
        this.workspaceNamingPolicy = workspaceNamingPolicy;
    }

    @Transactional
    public Workspace getOrCreatePersonalWorkspace(User user) {
        Workspace existingWorkspace = workspaceRepository.findByOwnerIdAndPersonalTrue(user.getId()).orElse(null);
        if (existingWorkspace != null) {
            return existingWorkspace;
        }

        try {
            return workspaceRepository.saveAndFlush(buildPersonalWorkspace(user));
        } catch (DataIntegrityViolationException exception) {
            Workspace concurrentWorkspace = workspaceRepository.findByOwnerIdAndPersonalTrue(user.getId()).orElse(null);
            if (concurrentWorkspace != null) {
                return concurrentWorkspace;
            }
            throw exception;
        }
    }

    private Workspace buildPersonalWorkspace(User user) {
        Workspace workspace = new Workspace();
        workspace.setOwner(user);
        workspace.setPersonal(true);
        workspace.setSlug(workspaceSlugPolicy.buildPersonalSlug(user.getUsername()));
        workspace.setName(workspaceNamingPolicy.buildPersonalName(user));
        workspace.setDescription(workspaceNamingPolicy.buildPersonalDescription());
        return workspace;
    }
}
