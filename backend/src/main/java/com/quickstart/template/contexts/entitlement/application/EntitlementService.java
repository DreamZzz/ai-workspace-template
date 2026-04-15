package com.quickstart.template.contexts.entitlement.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.entitlement.api.dto.EntitlementStatusDTO;
import com.quickstart.template.contexts.entitlement.domain.WorkspaceDailyUsage;
import com.quickstart.template.contexts.entitlement.domain.WorkspaceEntitlement;
import com.quickstart.template.contexts.entitlement.infrastructure.persistence.WorkspaceDailyUsageRepository;
import com.quickstart.template.contexts.entitlement.infrastructure.persistence.WorkspaceEntitlementRepository;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class EntitlementService {
    public static final String BLOCKING_REASON_DAILY_QUOTA_EXCEEDED = "DAILY_QUOTA_EXCEEDED";

    private final WorkspaceService workspaceService;
    private final WorkspaceEntitlementRepository workspaceEntitlementRepository;
    private final WorkspaceDailyUsageRepository workspaceDailyUsageRepository;
    private final int defaultFreeDailyQuota;
    private final int defaultInitialCredits;

    public EntitlementService(
            WorkspaceService workspaceService,
            WorkspaceEntitlementRepository workspaceEntitlementRepository,
            WorkspaceDailyUsageRepository workspaceDailyUsageRepository,
            @Value("${app.entitlement.free-daily-quota:10}") int defaultFreeDailyQuota,
            @Value("${app.entitlement.initial-credit-balance:0}") int defaultInitialCredits
    ) {
        this.workspaceService = workspaceService;
        this.workspaceEntitlementRepository = workspaceEntitlementRepository;
        this.workspaceDailyUsageRepository = workspaceDailyUsageRepository;
        this.defaultFreeDailyQuota = defaultFreeDailyQuota;
        this.defaultInitialCredits = defaultInitialCredits;
    }

    @Transactional
    public EntitlementStatusDTO getStatusForUser(User user) {
        Workspace workspace = workspaceService.getOrCreatePersonalWorkspace(user);
        return getStatusForWorkspace(workspace);
    }

    @Transactional
    public EntitlementStatusDTO getStatusForWorkspace(Workspace workspace) {
        WorkspaceEntitlement entitlement = getOrCreateEntitlement(workspace);
        WorkspaceDailyUsage usage = getOrCreateUsage(workspace);
        return toDto(workspace.getId(), entitlement, usage, usage.getUsedCount() < entitlement.getDailyQuota() || entitlement.getCreditBalance() > 0);
    }

    @Transactional
    public EntitlementConsumptionResult checkAndConsume(Workspace workspace) {
        WorkspaceEntitlement entitlement = getOrCreateEntitlementForUpdate(workspace);
        WorkspaceDailyUsage usage = getOrCreateUsageForUpdate(workspace);

        int usedToday = usage.getUsedCount();
        if (usedToday < entitlement.getDailyQuota()) {
            usage.setUsedCount(usedToday + 1);
            workspaceDailyUsageRepository.save(usage);
            return EntitlementConsumptionResult.allowed(toDto(workspace.getId(), entitlement, usage, true), false);
        }

        if (entitlement.getCreditBalance() > 0) {
            entitlement.setCreditBalance(entitlement.getCreditBalance() - 1);
            workspaceEntitlementRepository.save(entitlement);
            return EntitlementConsumptionResult.allowed(toDto(workspace.getId(), entitlement, usage, true), true);
        }

        return EntitlementConsumptionResult.blocked(
                BLOCKING_REASON_DAILY_QUOTA_EXCEEDED,
                toDto(workspace.getId(), entitlement, usage, false)
        );
    }

    @Transactional(readOnly = true)
    public long countBlockedWorkspaces() {
        long blocked = 0;
        for (WorkspaceEntitlement entitlement : workspaceEntitlementRepository.findAll()) {
            WorkspaceDailyUsage usage = workspaceDailyUsageRepository
                    .findByWorkspaceIdAndUsageDate(entitlement.getWorkspace().getId(), LocalDate.now())
                    .orElse(null);
            int usedToday = usage == null ? 0 : usage.getUsedCount();
            if (usedToday >= entitlement.getDailyQuota() && entitlement.getCreditBalance() <= 0) {
                blocked += 1;
            }
        }
        return blocked;
    }

    @Transactional(readOnly = true)
    public int getDefaultFreeDailyQuota() {
        return defaultFreeDailyQuota;
    }

    @Transactional(readOnly = true)
    public int getDefaultInitialCredits() {
        return defaultInitialCredits;
    }

    private WorkspaceEntitlement getOrCreateEntitlement(Workspace workspace) {
        return workspaceEntitlementRepository.findByWorkspaceId(workspace.getId())
                .orElseGet(() -> createDefaultEntitlement(workspace));
    }

    private WorkspaceEntitlement getOrCreateEntitlementForUpdate(Workspace workspace) {
        return workspaceEntitlementRepository.findByWorkspaceIdForUpdate(workspace.getId())
                .orElseGet(() -> createDefaultEntitlement(workspace));
    }

    private WorkspaceDailyUsage getOrCreateUsage(Workspace workspace) {
        return workspaceDailyUsageRepository.findByWorkspaceIdAndUsageDate(workspace.getId(), LocalDate.now())
                .orElseGet(() -> createUsage(workspace));
    }

    private WorkspaceDailyUsage getOrCreateUsageForUpdate(Workspace workspace) {
        return workspaceDailyUsageRepository.findByWorkspaceIdAndUsageDateForUpdate(workspace.getId(), LocalDate.now())
                .orElseGet(() -> createUsage(workspace));
    }

    private WorkspaceEntitlement createDefaultEntitlement(Workspace workspace) {
        WorkspaceEntitlement entitlement = new WorkspaceEntitlement();
        entitlement.setWorkspace(workspace);
        entitlement.setDailyQuota(defaultFreeDailyQuota);
        entitlement.setCreditBalance(defaultInitialCredits);
        entitlement.setStatus("ACTIVE");
        return workspaceEntitlementRepository.save(entitlement);
    }

    private WorkspaceDailyUsage createUsage(Workspace workspace) {
        WorkspaceDailyUsage usage = new WorkspaceDailyUsage();
        usage.setWorkspace(workspace);
        usage.setUsageDate(LocalDate.now());
        usage.setUsedCount(0);
        return workspaceDailyUsageRepository.save(usage);
    }

    private EntitlementStatusDTO toDto(Long workspaceId, WorkspaceEntitlement entitlement, WorkspaceDailyUsage usage, boolean allowed) {
        EntitlementStatusDTO dto = new EntitlementStatusDTO();
        dto.setWorkspaceId(workspaceId);
        dto.setDailyQuota(entitlement.getDailyQuota());
        dto.setUsedToday(usage.getUsedCount());
        dto.setFreeRemaining(Math.max(entitlement.getDailyQuota() - usage.getUsedCount(), 0));
        dto.setCreditBalance(entitlement.getCreditBalance());
        dto.setAllowed(allowed);
        dto.setBlockingReason(allowed ? null : BLOCKING_REASON_DAILY_QUOTA_EXCEEDED);
        return dto;
    }
}
