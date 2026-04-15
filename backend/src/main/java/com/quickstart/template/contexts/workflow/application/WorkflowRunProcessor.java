package com.quickstart.template.contexts.workflow.application;

import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionContext;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionResult;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionTemplate;
import com.quickstart.template.contexts.workflow.application.template.WorkflowTemplateRegistry;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.domain.WorkflowTask;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowRunRepository;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowTaskRepository;
import com.quickstart.template.contexts.workflow.application.task.WorkflowTaskAdapter;
import com.quickstart.template.contexts.workflow.application.task.WorkflowTaskDispatcher;
import com.quickstart.template.contexts.workflow.application.task.WorkflowTaskRegistry;
import com.quickstart.template.contexts.workflow.application.task.WorkflowTaskSubmission;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class WorkflowRunProcessor {
    private static final String RUNNING = "RUNNING";
    private static final String COMPLETED = "COMPLETED";
    private static final String FAILED = "FAILED";
    private static final String CANCELLED = "CANCELLED";

    private final WorkflowRunRepository workflowRunRepository;
    private final WorkflowEventLogService workflowEventLogService;
    private final WorkflowPayloadCodec workflowPayloadCodec;
    private final WorkflowTemplateRegistry workflowTemplateRegistry;
    private final ArtifactService artifactService;
    private final SessionService sessionService;
    private final WorkflowTaskRepository workflowTaskRepository;
    private final WorkflowTaskRegistry workflowTaskRegistry;
    private final WorkflowTaskDispatcher workflowTaskDispatcher;

    public WorkflowRunProcessor(
            WorkflowRunRepository workflowRunRepository,
            WorkflowEventLogService workflowEventLogService,
            WorkflowPayloadCodec workflowPayloadCodec,
            WorkflowTemplateRegistry workflowTemplateRegistry,
            ArtifactService artifactService,
            SessionService sessionService,
            WorkflowTaskRepository workflowTaskRepository,
            WorkflowTaskRegistry workflowTaskRegistry,
            WorkflowTaskDispatcher workflowTaskDispatcher
    ) {
        this.workflowRunRepository = workflowRunRepository;
        this.workflowEventLogService = workflowEventLogService;
        this.workflowPayloadCodec = workflowPayloadCodec;
        this.workflowTemplateRegistry = workflowTemplateRegistry;
        this.artifactService = artifactService;
        this.sessionService = sessionService;
        this.workflowTaskRepository = workflowTaskRepository;
        this.workflowTaskRegistry = workflowTaskRegistry;
        this.workflowTaskDispatcher = workflowTaskDispatcher;
    }

    @Transactional
    public void executeRun(Long runId) {
        WorkflowRun run = workflowRunRepository.findById(runId).orElse(null);
        if (run == null || isTerminal(run.getStatus())) {
            return;
        }

        try {
            Map<String, Object> input = workflowPayloadCodec.sanitizeInput(workflowPayloadCodec.readJsonMap(run.getInputJson()));
            String inputText = workflowPayloadCodec.extractInputText(input);
            WorkflowExecutionTemplate template = workflowTemplateRegistry.resolveForExecution(run.getWorkflowType());

            workflowEventLogService.appendEvent(
                    run,
                    "progress",
                    "dispatch",
                    RUNNING,
                    "Workflow dispatch started",
                    input,
                    null,
                    run.getRequestId(),
                    "dispatch",
                    run.getTaskState()
            );

            if ("ASYNC_TASK".equalsIgnoreCase(template.getExecutionMode())) {
                queueTask(run, template, input, inputText);
                return;
            }

            run.setTaskState("PROCESSING");
            run.setCurrentPhase("processing");
            workflowRunRepository.save(run);

            WorkflowExecutionResult result = template.execute(new WorkflowExecutionContext(run, input, inputText));
            completeRun(run, result);

            if (result.assistantMessage() != null && !result.assistantMessage().isBlank()) {
                sessionService.appendAssistantEntry(
                        run.getSession(),
                        result.assistantMessage(),
                        workflowPayloadCodec.writeJson(Map.of("runId", run.getId(), "requestId", run.getRequestId()))
                );
            }
        } catch (Exception exception) {
            run.setStatus(FAILED);
            run.setErrorMessage(exception.getMessage());
            run.setTaskState("FAILED");
            run.setCurrentPhase("failed");
            run.setCompletedAt(LocalDateTime.now());
            workflowRunRepository.save(run);
            workflowEventLogService.appendEvent(run, "error", "run", FAILED, exception.getMessage(), null, null, run.getRequestId(), "failed", "FAILED");
        }
    }

    private void queueTask(WorkflowRun run, WorkflowExecutionTemplate template, Map<String, Object> input, String inputText) {
        WorkflowTaskAdapter adapter = workflowTaskRegistry.resolve(template.getTaskType());
        WorkflowTaskSubmission submission = adapter.submit(run, input, inputText);

        WorkflowTask task = new WorkflowTask();
        task.setRun(run);
        task.setTaskType(template.getTaskType());
        task.setProviderName(adapter.getProviderName());
        task.setTaskState(submission.taskState());
        task.setExternalTaskId(submission.externalTaskId());
        task.setRequestId(run.getRequestId());
        task.setPhase(submission.phase());
        task.setAttemptCount(0);
        task.setLastPolledAt(LocalDateTime.now());
        WorkflowTask savedTask = workflowTaskRepository.save(task);

        run.setExecutionMode(template.getExecutionMode());
        run.setTaskState(submission.taskState());
        run.setCurrentPhase(submission.phase());
        workflowRunRepository.save(run);

        workflowEventLogService.appendEvent(
                run,
                "status",
                "task",
                RUNNING,
                submission.message(),
                Map.of("taskId", savedTask.getId(), "provider", savedTask.getProviderName()),
                null,
                run.getRequestId(),
                submission.phase(),
                submission.taskState()
        );

        workflowTaskDispatcher.dispatchAfterCommit(savedTask.getId());
    }

    private void completeRun(WorkflowRun run, WorkflowExecutionResult result) {
        if (isTerminal(run.getStatus())) {
            return;
        }

        workflowEventLogService.appendEvent(
                run,
                "delta",
                "run",
                RUNNING,
                "Workflow produced output",
                null,
                Map.of("summary", result.summary()),
                run.getRequestId(),
                "processing",
                "PROCESSING"
        );

        artifactService.createGeneratedArtifact(
                run,
                result.artifactName(),
                result.artifactType(),
                result.artifactContent()
        );

        run.setSummary(result.summary());
        run.setStatus(COMPLETED);
        run.setTaskState("COMPLETED");
        run.setCurrentPhase("completed");
        run.setCompletedAt(LocalDateTime.now());
        workflowRunRepository.save(run);

        workflowEventLogService.appendEvent(
                run,
                "output",
                "run",
                COMPLETED,
                "Workflow completed",
                null,
                result.output(),
                run.getRequestId(),
                "completed",
                "COMPLETED"
        );
    }

    private boolean isTerminal(String status) {
        return COMPLETED.equals(status) || FAILED.equals(status) || CANCELLED.equals(status);
    }
}
