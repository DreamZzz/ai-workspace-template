package com.quickstart.template.contexts.workflow.application;

import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionContext;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionResult;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionTemplate;
import com.quickstart.template.contexts.workflow.application.template.WorkflowTemplateRegistry;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowRunRepository;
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

    public WorkflowRunProcessor(
            WorkflowRunRepository workflowRunRepository,
            WorkflowEventLogService workflowEventLogService,
            WorkflowPayloadCodec workflowPayloadCodec,
            WorkflowTemplateRegistry workflowTemplateRegistry,
            ArtifactService artifactService,
            SessionService sessionService
    ) {
        this.workflowRunRepository = workflowRunRepository;
        this.workflowEventLogService = workflowEventLogService;
        this.workflowPayloadCodec = workflowPayloadCodec;
        this.workflowTemplateRegistry = workflowTemplateRegistry;
        this.artifactService = artifactService;
        this.sessionService = sessionService;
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
                    null
            );

            WorkflowExecutionResult result = template.execute(new WorkflowExecutionContext(run, input, inputText));
            completeRun(run, result);

            if (result.assistantMessage() != null && !result.assistantMessage().isBlank()) {
                sessionService.appendAssistantEntry(
                        run.getSession(),
                        result.assistantMessage(),
                        workflowPayloadCodec.writeJson(Map.of("runId", run.getId()))
                );
            }
        } catch (Exception exception) {
            run.setStatus(FAILED);
            run.setErrorMessage(exception.getMessage());
            run.setCompletedAt(LocalDateTime.now());
            workflowRunRepository.save(run);
            workflowEventLogService.appendEvent(run, "error", "run", FAILED, exception.getMessage(), null, null);
        }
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
                Map.of("summary", result.summary())
        );

        artifactService.createGeneratedArtifact(
                run,
                result.artifactName(),
                result.artifactType(),
                result.artifactContent()
        );

        run.setSummary(result.summary());
        run.setStatus(COMPLETED);
        run.setCompletedAt(LocalDateTime.now());
        workflowRunRepository.save(run);

        workflowEventLogService.appendEvent(
                run,
                "output",
                "run",
                COMPLETED,
                "Workflow completed",
                null,
                result.output()
        );
    }

    private boolean isTerminal(String status) {
        return COMPLETED.equals(status) || FAILED.equals(status) || CANCELLED.equals(status);
    }
}
