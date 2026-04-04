package com.quickstart.template.contexts.workflow.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.artifact.api.dto.ArtifactDTO;
import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.workflow.application.runtime.WorkflowRuntimeDispatcher;
import com.quickstart.template.contexts.workflow.application.template.WorkflowTemplateRegistry;
import com.quickstart.template.contexts.workflow.api.dto.CreateRunRequest;
import com.quickstart.template.contexts.workflow.api.dto.RunActionRequest;
import com.quickstart.template.contexts.workflow.api.dto.RunDTO;
import com.quickstart.template.contexts.workflow.api.dto.RunEventDTO;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowRunRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class WorkflowRunService {
    private static final List<String> TERMINAL_STATUSES = List.of("COMPLETED", "FAILED", "CANCELLED");

    private final WorkflowRunRepository workflowRunRepository;
    private final SessionService sessionService;
    private final ArtifactService artifactService;
    private final WorkflowEventLogService workflowEventLogService;
    private final WorkflowPayloadCodec workflowPayloadCodec;
    private final WorkflowTemplateRegistry workflowTemplateRegistry;
    private final WorkflowRuntimeDispatcher workflowRuntimeDispatcher;

    public WorkflowRunService(
            WorkflowRunRepository workflowRunRepository,
            SessionService sessionService,
            ArtifactService artifactService,
            WorkflowEventLogService workflowEventLogService,
            WorkflowPayloadCodec workflowPayloadCodec,
            WorkflowTemplateRegistry workflowTemplateRegistry,
            WorkflowRuntimeDispatcher workflowRuntimeDispatcher
    ) {
        this.workflowRunRepository = workflowRunRepository;
        this.sessionService = sessionService;
        this.artifactService = artifactService;
        this.workflowEventLogService = workflowEventLogService;
        this.workflowPayloadCodec = workflowPayloadCodec;
        this.workflowTemplateRegistry = workflowTemplateRegistry;
        this.workflowRuntimeDispatcher = workflowRuntimeDispatcher;
    }

    @Transactional(readOnly = true)
    public List<RunDTO> listRuns(User user, Long sessionId) {
        List<WorkflowRun> runs = sessionId == null
                ? workflowRunRepository.findAllByOwnerIdOrderByCreatedAtDesc(user.getId())
                : workflowRunRepository.findAllByOwnerIdAndSessionIdOrderByCreatedAtDesc(user.getId(), sessionId);
        return runs.stream().map(run -> toDto(run, false)).toList();
    }

    @Transactional(readOnly = true)
    public Optional<RunDTO> getRun(User user, Long runId) {
        return workflowRunRepository.findByIdAndOwnerId(runId, user.getId())
                .map(run -> toDto(run, true));
    }

    @Transactional
    public RunDTO createRun(User user, CreateRunRequest request) {
        WorkspaceSession session = sessionService.findOwnedSession(request.getSessionId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        WorkflowRun run = new WorkflowRun();
        run.setOwner(user);
        run.setWorkspace(session.getWorkspace());
        run.setSession(session);
        run.setWorkflowType(workflowTemplateRegistry.normalizeWorkflowType(request.getWorkflowType()));
        run.setStatus("RUNNING");
        run.setInputJson(workflowPayloadCodec.writeJson(workflowPayloadCodec.sanitizeInput(request.getInput())));
        run.setStartedAt(LocalDateTime.now());
        WorkflowRun savedRun = workflowRunRepository.save(run);

        String inputText = workflowPayloadCodec.extractInputText(workflowPayloadCodec.readJsonMap(savedRun.getInputJson()));
        if (inputText != null && !inputText.isBlank()) {
            sessionService.appendUserEntry(
                    session,
                    inputText,
                    workflowPayloadCodec.writeJson(Map.of("runId", savedRun.getId()))
            );
        }

        workflowEventLogService.appendEvent(savedRun, "status", "prepare", "RUNNING", "Run created", Map.of(
                "workflowType", savedRun.getWorkflowType(),
                "sessionId", savedRun.getSession().getId()
        ), null);

        workflowRuntimeDispatcher.dispatchAfterCommit(savedRun.getId());
        return toDto(savedRun, true);
    }

    @Transactional
    public Optional<RunDTO> applyAction(User user, Long runId, RunActionRequest request) {
        Optional<WorkflowRun> runOpt = workflowRunRepository.findByIdAndOwnerId(runId, user.getId());
        if (runOpt.isEmpty()) {
            return Optional.empty();
        }

        WorkflowRun run = runOpt.get();
        String action = request.getAction() == null ? "" : request.getAction().trim().toLowerCase();

        if ("cancel".equals(action) && !isTerminal(run.getStatus())) {
            run.setStatus("CANCELLED");
            run.setCompletedAt(LocalDateTime.now());
            workflowRunRepository.save(run);
            workflowEventLogService.appendEvent(run, "status", "cancel", "CANCELLED", "Run cancelled", null, null);
        } else if ("retry".equals(action) && isTerminal(run.getStatus())) {
            run.setStatus("RUNNING");
            run.setSummary(null);
            run.setErrorMessage(null);
            run.setStartedAt(LocalDateTime.now());
            run.setCompletedAt(null);
            workflowRunRepository.save(run);
            workflowEventLogService.appendEvent(run, "status", "retry", "RUNNING", "Run retried", null, null);
            workflowRuntimeDispatcher.dispatchAfterCommit(run.getId());
        }

        return Optional.of(toDto(run, true));
    }

    @Transactional(readOnly = true)
    public List<RunEventDTO> listEventsSince(User user, Long runId, Long lastEventId) {
        WorkflowRun run = workflowRunRepository.findByIdAndOwnerId(runId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Run not found"));
        return workflowEventLogService.listEventDtosSince(run.getId(), lastEventId);
    }

    @Transactional(readOnly = true)
    public boolean isTerminal(User user, Long runId) {
        return workflowRunRepository.findByIdAndOwnerId(runId, user.getId())
                .map(run -> isTerminal(run.getStatus()))
                .orElse(true);
    }

    private RunDTO toDto(WorkflowRun run, boolean includeDetails) {
        RunDTO dto = new RunDTO(
                run.getId(),
                run.getWorkspace().getId(),
                run.getSession().getId(),
                run.getWorkflowType(),
                run.getStatus(),
                workflowPayloadCodec.readJsonMap(run.getInputJson()),
                run.getSummary(),
                run.getErrorMessage(),
                run.getStartedAt(),
                run.getCompletedAt(),
                run.getCreatedAt(),
                run.getUpdatedAt()
        );
        if (includeDetails) {
            dto.setEvents(workflowEventLogService.listEventDtos(run.getId()));
            dto.setArtifacts(artifactService.listArtifactsForRun(run.getId()));
        }
        return dto;
    }

    private boolean isTerminal(String status) {
        return status != null && TERMINAL_STATUSES.contains(status);
    }
}
