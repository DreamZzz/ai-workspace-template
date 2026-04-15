package com.quickstart.template.contexts.entitlement.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.entitlement.api.dto.EntitlementStatusDTO;
import com.quickstart.template.contexts.entitlement.domain.WorkspaceDailyUsage;
import com.quickstart.template.contexts.entitlement.domain.WorkspaceEntitlement;
import com.quickstart.template.contexts.entitlement.infrastructure.persistence.WorkspaceDailyUsageRepository;
import com.quickstart.template.contexts.entitlement.infrastructure.persistence.WorkspaceEntitlementRepository;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntitlementServiceTest {

    @Test
    @DisplayName("checkAndConsume should use free daily quota before credits")
    void checkAndConsume_ShouldUseDailyQuotaFirst() {
        Workspace workspace = buildWorkspace();
        WorkspaceEntitlement entitlement = buildEntitlement(workspace, 3, 2);
        WorkspaceDailyUsage usage = buildUsage(workspace, 1);

        WorkspaceService workspaceService = mock(WorkspaceService.class);
        WorkspaceEntitlementRepository entitlementRepository = mock(WorkspaceEntitlementRepository.class);
        WorkspaceDailyUsageRepository usageRepository = mock(WorkspaceDailyUsageRepository.class);
        when(entitlementRepository.findByWorkspaceIdForUpdate(1L)).thenReturn(Optional.of(entitlement));
        when(usageRepository.findByWorkspaceIdAndUsageDateForUpdate(1L, LocalDate.now())).thenReturn(Optional.of(usage));
        when(usageRepository.save(any(WorkspaceDailyUsage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EntitlementService service = new EntitlementService(workspaceService, entitlementRepository, usageRepository, 3, 2);
        EntitlementConsumptionResult result = service.checkAndConsume(workspace);

        assertTrue(result.allowed());
        assertFalse(result.consumedCredit());
        assertEquals(2, usage.getUsedCount());
        assertEquals(1, result.status().getFreeRemaining());
        verify(usageRepository).save(usage);
        verify(entitlementRepository, never()).save(any());
    }

    @Test
    @DisplayName("checkAndConsume should consume credit after free daily quota is exhausted")
    void checkAndConsume_ShouldConsumeCreditWhenFreeQuotaIsExhausted() {
        Workspace workspace = buildWorkspace();
        WorkspaceEntitlement entitlement = buildEntitlement(workspace, 2, 1);
        WorkspaceDailyUsage usage = buildUsage(workspace, 2);

        WorkspaceService workspaceService = mock(WorkspaceService.class);
        WorkspaceEntitlementRepository entitlementRepository = mock(WorkspaceEntitlementRepository.class);
        WorkspaceDailyUsageRepository usageRepository = mock(WorkspaceDailyUsageRepository.class);
        when(entitlementRepository.findByWorkspaceIdForUpdate(1L)).thenReturn(Optional.of(entitlement));
        when(usageRepository.findByWorkspaceIdAndUsageDateForUpdate(1L, LocalDate.now())).thenReturn(Optional.of(usage));
        when(entitlementRepository.save(any(WorkspaceEntitlement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EntitlementService service = new EntitlementService(workspaceService, entitlementRepository, usageRepository, 2, 1);
        EntitlementConsumptionResult result = service.checkAndConsume(workspace);

        assertTrue(result.allowed());
        assertTrue(result.consumedCredit());
        assertEquals(0, entitlement.getCreditBalance());
        assertEquals(0, result.status().getFreeRemaining());
        verify(entitlementRepository).save(entitlement);
        verify(usageRepository, never()).save(any());
    }

    @Test
    @DisplayName("checkAndConsume should block when free quota and credits are both exhausted")
    void checkAndConsume_ShouldBlockWhenAllQuotaIsExhausted() {
        Workspace workspace = buildWorkspace();
        WorkspaceEntitlement entitlement = buildEntitlement(workspace, 1, 0);
        WorkspaceDailyUsage usage = buildUsage(workspace, 1);

        WorkspaceService workspaceService = mock(WorkspaceService.class);
        WorkspaceEntitlementRepository entitlementRepository = mock(WorkspaceEntitlementRepository.class);
        WorkspaceDailyUsageRepository usageRepository = mock(WorkspaceDailyUsageRepository.class);
        when(entitlementRepository.findByWorkspaceIdForUpdate(1L)).thenReturn(Optional.of(entitlement));
        when(usageRepository.findByWorkspaceIdAndUsageDateForUpdate(1L, LocalDate.now())).thenReturn(Optional.of(usage));

        EntitlementService service = new EntitlementService(workspaceService, entitlementRepository, usageRepository, 1, 0);
        EntitlementConsumptionResult result = service.checkAndConsume(workspace);

        assertFalse(result.allowed());
        assertEquals(EntitlementService.BLOCKING_REASON_DAILY_QUOTA_EXCEEDED, result.blockingReason());
        assertEquals(0, result.status().getCreditBalance());
        assertFalse(result.status().getAllowed());
    }

    @Test
    @DisplayName("getStatusForUser should create or resolve personal workspace entitlement")
    void getStatusForUser_ShouldReturnWorkspaceScopedStatus() {
        User user = new User();
        user.setId(2L);
        Workspace workspace = buildWorkspace();
        WorkspaceEntitlement entitlement = buildEntitlement(workspace, 5, 3);
        WorkspaceDailyUsage usage = buildUsage(workspace, 2);

        WorkspaceService workspaceService = mock(WorkspaceService.class);
        WorkspaceEntitlementRepository entitlementRepository = mock(WorkspaceEntitlementRepository.class);
        WorkspaceDailyUsageRepository usageRepository = mock(WorkspaceDailyUsageRepository.class);
        when(workspaceService.getOrCreatePersonalWorkspace(user)).thenReturn(workspace);
        when(entitlementRepository.findByWorkspaceId(1L)).thenReturn(Optional.of(entitlement));
        when(usageRepository.findByWorkspaceIdAndUsageDate(1L, LocalDate.now())).thenReturn(Optional.of(usage));

        EntitlementService service = new EntitlementService(workspaceService, entitlementRepository, usageRepository, 5, 3);
        EntitlementStatusDTO status = service.getStatusForUser(user);

        assertEquals(1L, status.getWorkspaceId());
        assertEquals(5, status.getDailyQuota());
        assertEquals(2, status.getUsedToday());
        assertEquals(3, status.getFreeRemaining());
        assertEquals(3, status.getCreditBalance());
        assertTrue(status.getAllowed());
    }

    private Workspace buildWorkspace() {
        Workspace workspace = new Workspace();
        workspace.setId(1L);
        workspace.setName("Personal Workspace");
        return workspace;
    }

    private WorkspaceEntitlement buildEntitlement(Workspace workspace, int dailyQuota, int creditBalance) {
        WorkspaceEntitlement entitlement = new WorkspaceEntitlement();
        entitlement.setWorkspace(workspace);
        entitlement.setDailyQuota(dailyQuota);
        entitlement.setCreditBalance(creditBalance);
        entitlement.setStatus("ACTIVE");
        return entitlement;
    }

    private WorkspaceDailyUsage buildUsage(Workspace workspace, int usedCount) {
        WorkspaceDailyUsage usage = new WorkspaceDailyUsage();
        usage.setWorkspace(workspace);
        usage.setUsageDate(LocalDate.now());
        usage.setUsedCount(usedCount);
        return usage;
    }
}
