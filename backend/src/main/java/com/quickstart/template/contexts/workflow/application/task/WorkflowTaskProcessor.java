package com.quickstart.template.contexts.workflow.application.task;

import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.contexts.workflow.application.WorkflowEventLogService;
import com.quickstart.template.contexts.workflow.application.WorkflowPayloadCodec;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.domain.WorkflowTask;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowRunRepository;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class WorkflowTaskProcessor {
    private final WorkflowTaskRepository workflowTaskRepository;
    private final WorkflowRunRepository workflowRunRepository;
    private final WorkflowTaskRegistry workflowTaskRegistry;
    private final WorkflowPayloadCodec workflowPayloadCodec;
    private final WorkflowEventLogService workflowEventLogService;
    private final ArtifactService artifactService;
    private final SessionService sessionService;

    public WorkflowTaskProcessor(
            WorkflowTaskRepository workflowTaskRepository,
            WorkflowRunRepository workflowRunRepository,
            WorkflowTaskRegistry workflowTaskRegistry,
            WorkflowPayloadCodec workflowPayloadCodec,
            WorkflowEventLogService workflowEventLogService,
            ArtifactService artifactService,
            SessionService sessionService
    ) {
        this.workflowTaskRepository = workflowTaskRepository;
        this.workflowRunRepository = workflowRunRepository;
        this.workflowTaskRegistry = workflowTaskRegistry;
        this.workflowPayloadCodec = workflowPayloadCodec;
        this.workflowEventLogService = workflowEventLogService;
        this.artifactService = artifactService;
        this.sessionService = sessionService;
    }

    @Transactional
    public boolean process(Long taskId) {
        WorkflowTask task = workflowTaskRepository.findById(taskId).orElse(null);
        if (task == null) {
            return true;
        }

        WorkflowRun run = workflowRunRepository.findById(task.getRun().getId()).orElse(null);
        if (run == null || isTerminal(run.getStatus())) {
            return true;
        }

        WorkflowTaskAdapter adapter = workflowTaskRegistry.resolve(task.getTaskType());
        Map<String, Object> input = workflowPayloadCodec.sanitizeInput(workflowPayloadCodec.readJsonMap(run.getInputJson()));
        String inputText = workflowPayloadCodec.extractInputText(input);

        if (task.getExternalTaskId() == null || task.getExternalTaskId().isBlank()) {
            WorkflowTaskSubmission submission = adapter.submit(run, input, inputText);
            task.setExternalTaskId(submission.externalTaskId());
            task.setTaskState(submission.taskState());
            task.setPhase(submission.phase());
            task.setLastPolledAt(LocalDateTime.now());
            task.setRequestId(run.getRequestId());
            workflowTaskRepository.save(task);

            run.setTaskState(submission.taskState());
            run.setCurrentPhase(submission.phase());
            run.setExecutionMode("ASYNC_TASK");
            workflowRunRepository.save(run);

            workflowEventLogService.appendEvent(
                    run,
                    "status",
                    "task",
                    run.getStatus(),
                    submission.message(),
                    Map.of("taskId", task.getId(), "provider", task.getProviderName()),
                    null,
                    run.getRequestId(),
                    submission.phase(),
                    submission.taskState()
            );
            return false;
        }

        task.setAttemptCount((task.getAttemptCount() == null ? 0 : task.getAttemptCount()) + 1);
        task.setLastPolledAt(LocalDateTime.now());
        WorkflowTaskPollResult pollResult = adapter.poll(task, run, input, inputText);
        task.setTaskState(pollResult.taskState());
        task.setPhase(pollResult.phase());
        task.setErrorMessage(pollResult.errorMessage());
        workflowTaskRepository.save(task);

        run.setTaskState(pollResult.taskState());
        run.setCurrentPhase(pollResult.phase());
        workflowRunRepository.save(run);

        workflowEventLogService.appendEvent(
                run,
                pollResult.terminal() ? "output" : "progress",
                "task",
                run.getStatus(),
                pollResult.message(),
                Map.of("taskId", task.getId(), "provider", task.getProviderName(), "attemptCount", task.getAttemptCount()),
                pollResult.output(),
                run.getRequestId(),
                pollResult.phase(),
                pollResult.taskState()
        );

        if (!pollResult.terminal()) {
            return false;
        }

        if ("FAILED".equalsIgnoreCase(pollResult.taskState())) {
            run.setStatus("FAILED");
            run.setErrorMessage(pollResult.errorMessage());
            run.setCompletedAt(LocalDateTime.now());
            workflowRunRepository.save(run);
            return true;
        }

        artifactService.createGeneratedArtifact(
                run,
                pollResult.artifactName(),
                pollResult.artifactType(),
                pollResult.artifactContent()
        );
        run.setSummary(pollResult.summary());
        run.setStatus("COMPLETED");
        run.setTaskState("COMPLETED");
        run.setCurrentPhase(pollResult.phase());
        run.setCompletedAt(LocalDateTime.now());
        workflowRunRepository.save(run);

        if (pollResult.assistantMessage() != null && !pollResult.assistantMessage().isBlank()) {
            sessionService.appendAssistantEntry(
                    run.getSession(),
                    pollResult.assistantMessage(),
                    workflowPayloadCodec.writeJson(Map.of("runId", run.getId(), "requestId", run.getRequestId()))
            );
        }

        return true;
    }

    private boolean isTerminal(String status) {
        return "COMPLETED".equals(status) || "FAILED".equals(status) || "CANCELLED".equals(status);
    }
}
