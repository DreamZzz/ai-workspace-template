package com.quickstart.template.contexts.workflow.application.task;

public record WorkflowTaskSubmission(
        String externalTaskId,
        String taskState,
        String phase,
        String message
) {
}
