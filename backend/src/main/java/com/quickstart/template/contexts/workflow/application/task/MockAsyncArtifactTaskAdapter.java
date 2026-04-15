package com.quickstart.template.contexts.workflow.application.task;

import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.domain.WorkflowTask;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class MockAsyncArtifactTaskAdapter implements WorkflowTaskAdapter {
    @Override
    public String getTaskType() {
        return "async-artifact-generation";
    }

    @Override
    public String getProviderName() {
        return "mock-async";
    }

    @Override
    public WorkflowTaskSubmission submit(WorkflowRun run, Map<String, Object> input, String inputText) {
        return new WorkflowTaskSubmission(
                "mock-task-" + UUID.randomUUID(),
                "QUEUED",
                "queued",
                "Async artifact task submitted"
        );
    }

    @Override
    public WorkflowTaskPollResult poll(WorkflowTask task, WorkflowRun run, Map<String, Object> input, String inputText) {
        int attempt = task.getAttemptCount() == null ? 0 : task.getAttemptCount();
        if (attempt <= 1) {
            return WorkflowTaskPollResult.progress("POLLING", "polling", "Waiting for async artifact provider");
        }
        if (attempt == 2) {
            return WorkflowTaskPollResult.progress("PROCESSING", "processing", "Preparing artifact output");
        }

        String summary = (inputText == null || inputText.isBlank())
                ? "Async artifact generation completed."
                : "Async artifact generated from: " + inputText;
        return WorkflowTaskPollResult.completed(
                "completed",
                "Async artifact task completed",
                summary,
                summary,
                "async-artifact-generation-result",
                "ASYNC_TEXT_ARTIFACT",
                summary,
                Map.of(
                        "artifactType", "ASYNC_TEXT_ARTIFACT",
                        "provider", getProviderName(),
                        "attemptCount", attempt
                )
        );
    }
}
