package com.quickstart.template.contexts.workspace.infrastructure.persistence;

import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {
    Optional<Workspace> findByOwnerIdAndPersonalTrue(Long ownerId);
}
