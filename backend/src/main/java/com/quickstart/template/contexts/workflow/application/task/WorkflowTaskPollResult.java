package com.quickstart.template.contexts.workflow.application.task;

import java.util.Map;

public record WorkflowTaskPollResult(
        String taskState,
        String phase,
        String message,
        boolean terminal,
        String errorMessage,
        String summary,
        String assistantMessage,
        String artifactName,
        String artifactType,
        String artifactContent,
        Map<String, Object> output
) {
    public static WorkflowTaskPollResult progress(String taskState, String phase, String message) {
        return new WorkflowTaskPollResult(taskState, phase, message, false, null, null, null, null, null, null, null);
    }

    public static WorkflowTaskPollResult completed(
            String phase,
            String message,
            String summary,
            String assistantMessage,
            String artifactName,
            String artifactType,
            String artifactContent,
            Map<String, Object> output
    ) {
        return new WorkflowTaskPollResult("COMPLETED", phase, message, true, null, summary, assistantMessage, artifactName, artifactType, artifactContent, output);
    }

    public static WorkflowTaskPollResult failed(String phase, String message, String errorMessage) {
        return new WorkflowTaskPollResult("FAILED", phase, message, true, errorMessage, null, null, null, null, null, null);
    }
}
