package com.quickstart.template.contexts.admin.application;

import com.quickstart.template.contexts.account.infrastructure.persistence.UserRepository;
import com.quickstart.template.contexts.admin.api.dto.AdminRunSummaryDTO;
import com.quickstart.template.contexts.admin.api.dto.AdminSystemSummaryDTO;
import com.quickstart.template.contexts.artifact.api.dto.ArtifactDTO;
import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.artifact.domain.Artifact;
import com.quickstart.template.contexts.artifact.infrastructure.persistence.ArtifactRepository;
import com.quickstart.template.contexts.entitlement.application.EntitlementService;
import com.quickstart.template.contexts.integration.api.dto.IntegrationStatusDTO;
import com.quickstart.template.contexts.integration.application.IntegrationService;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeSourceDTO;
import com.quickstart.template.contexts.knowledge.application.KnowledgeService;
import com.quickstart.template.contexts.knowledge.domain.KnowledgeSource;
import com.quickstart.template.contexts.knowledge.infrastructure.persistence.KnowledgeSourceRepository;
import com.quickstart.template.contexts.session.infrastructure.persistence.WorkspaceSessionRepository;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowTaskRepository;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowRunRepository;
import com.quickstart.template.contexts.workspace.infrastructure.persistence.WorkspaceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminDebugService {
    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceSessionRepository workspaceSessionRepository;
    private final WorkflowRunRepository workflowRunRepository;
    private final ArtifactRepository artifactRepository;
    private final KnowledgeSourceRepository knowledgeSourceRepository;
    private final WorkflowTaskRepository workflowTaskRepository;
    private final IntegrationService integrationService;
    private final ArtifactService artifactService;
    private final KnowledgeService knowledgeService;
    private final EntitlementService entitlementService;
    private final String workflowRuntimeMode;
    private final String analyticsProvider;

    public AdminDebugService(
            UserRepository userRepository,
            WorkspaceRepository workspaceRepository,
            WorkspaceSessionRepository workspaceSessionRepository,
            WorkflowRunRepository workflowRunRepository,
            ArtifactRepository artifactRepository,
            KnowledgeSourceRepository knowledgeSourceRepository,
            WorkflowTaskRepository workflowTaskRepository,
            IntegrationService integrationService,
            ArtifactService artifactService,
            KnowledgeService knowledgeService,
            EntitlementService entitlementService,
            @Value("${app.workflow.runtime.mode:in-process}") String workflowRuntimeMode,
            @Value("${app.analytics.provider:log}") String analyticsProvider
    ) {
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.workspaceSessionRepository = workspaceSessionRepository;
        this.workflowRunRepository = workflowRunRepository;
        this.artifactRepository = artifactRepository;
        this.knowledgeSourceRepository = knowledgeSourceRepository;
        this.workflowTaskRepository = workflowTaskRepository;
        this.integrationService = integrationService;
        this.artifactService = artifactService;
        this.knowledgeService = knowledgeService;
        this.entitlementService = entitlementService;
        this.workflowRuntimeMode = workflowRuntimeMode;
        this.analyticsProvider = analyticsProvider;
    }

    @Transactional(readOnly = true)
    public AdminSystemSummaryDTO buildSystemSummary() {
        List<IntegrationStatusDTO> integrations = integrationService.listStatuses();

        AdminSystemSummaryDTO dto = new AdminSystemSummaryDTO();
        dto.setGeneratedAt(LocalDateTime.now());
        dto.setTotalUsers(userRepository.count());
        dto.setTotalWorkspaces(workspaceRepository.count());
        dto.setTotalSessions(workspaceSessionRepository.count());
        dto.setTotalRuns(workflowRunRepository.count());
        dto.setTotalArtifacts(artifactRepository.count());
        dto.setTotalKnowledgeSources(knowledgeSourceRepository.count());
        dto.setIntegrationCount(integrations.size());
        dto.setConfiguredIntegrationCount((int) integrations.stream().filter(item -> Boolean.TRUE.equals(item.getConfigured())).count());
        dto.setHealthyIntegrationCount((int) integrations.stream().filter(item -> Boolean.TRUE.equals(item.getHealthy())).count());
        dto.setWorkflowRuntimeMode(workflowRuntimeMode);
        dto.setAnalyticsProvider(analyticsProvider);
        dto.setAnalyticsMode(analyticsProvider);
        dto.setTotalWorkflowTasks(workflowTaskRepository.count());
        dto.setFailedWorkflowTaskCount(workflowTaskRepository.countByTaskState("FAILED"));
        dto.setQuotaBlockedCount(entitlementService.countBlockedWorkspaces());
        dto.setDefaultDailyQuota(entitlementService.getDefaultFreeDailyQuota());
        dto.setDefaultInitialCredits(entitlementService.getDefaultInitialCredits());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<IntegrationStatusDTO> listIntegrationStatuses() {
        return integrationService.listStatuses();
    }

    @Transactional(readOnly = true)
    public List<AdminRunSummaryDTO> listRecentRuns(int limit) {
        return listRecentRuns(limit, null);
    }

    @Transactional(readOnly = true)
    public List<AdminRunSummaryDTO> listRecentRuns(int limit, String triggerScenario) {
        return workflowRunRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .filter(run -> triggerScenario == null || triggerScenario.isBlank()
                        || triggerScenario.equalsIgnoreCase(run.getTriggerScenario()))
                .limit(limit)
                .map(this::toRunDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KnowledgeSourceDTO> listRecentKnowledgeSources(int limit) {
        return knowledgeSourceRepository.findTop100ByOrderByUpdatedAtDesc().stream()
                .limit(limit)
                .map(knowledgeService::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ArtifactDTO> listRecentArtifacts(int limit) {
        return artifactRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .limit(limit)
                .map(artifactService::toDto)
                .toList();
    }

    private AdminRunSummaryDTO toRunDto(WorkflowRun run) {
        AdminRunSummaryDTO dto = new AdminRunSummaryDTO();
        dto.setId(run.getId());
        dto.setOwnerId(run.getOwner() == null ? null : run.getOwner().getId());
        dto.setOwnerUsername(run.getOwner() == null ? null : run.getOwner().getUsername());
        dto.setWorkspaceId(run.getWorkspace() == null ? null : run.getWorkspace().getId());
        dto.setSessionId(run.getSession() == null ? null : run.getSession().getId());
        dto.setWorkflowType(run.getWorkflowType());
        dto.setStatus(run.getStatus());
        dto.setSummary(run.getSummary());
        dto.setError(run.getErrorMessage());
        dto.setExecutionMode(run.getExecutionMode());
        dto.setTaskState(run.getTaskState());
        dto.setRequestId(run.getRequestId());
        dto.setPhase(run.getCurrentPhase());
        dto.setBlockingReason(run.getBlockingReason());
        dto.setTriggerScenario(run.getTriggerScenario());
        dto.setStartedAt(run.getStartedAt());
        dto.setCompletedAt(run.getCompletedAt());
        dto.setCreatedAt(run.getCreatedAt());
        dto.setUpdatedAt(run.getUpdatedAt());
        return dto;
    }
}
