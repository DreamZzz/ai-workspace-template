package com.quickstart.template.contexts.entitlement.infrastructure.persistence;

import com.quickstart.template.contexts.entitlement.domain.WorkspaceEntitlement;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkspaceEntitlementRepository extends JpaRepository<WorkspaceEntitlement, Long> {
    Optional<WorkspaceEntitlement> findByWorkspaceId(Long workspaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select entitlement from WorkspaceEntitlement entitlement where entitlement.workspace.id = :workspaceId")
    Optional<WorkspaceEntitlement> findByWorkspaceIdForUpdate(@Param("workspaceId") Long workspaceId);
}
