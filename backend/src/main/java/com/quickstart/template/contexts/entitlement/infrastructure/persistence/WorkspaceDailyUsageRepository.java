package com.quickstart.template.contexts.entitlement.infrastructure.persistence;

import com.quickstart.template.contexts.entitlement.domain.WorkspaceDailyUsage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface WorkspaceDailyUsageRepository extends JpaRepository<WorkspaceDailyUsage, Long> {
    Optional<WorkspaceDailyUsage> findByWorkspaceIdAndUsageDate(Long workspaceId, LocalDate usageDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select usage from WorkspaceDailyUsage usage where usage.workspace.id = :workspaceId and usage.usageDate = :usageDate")
    Optional<WorkspaceDailyUsage> findByWorkspaceIdAndUsageDateForUpdate(
            @Param("workspaceId") Long workspaceId,
            @Param("usageDate") LocalDate usageDate
    );
}
