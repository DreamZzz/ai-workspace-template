package com.quickstart.template.contexts.workflow.application.template;

import java.util.Map;

public record WorkflowExecutionResult(
        String summary,
        String assistantMessage,
        String artifactName,
        String artifactType,
        String artifactContent,
        Map<String, Object> output
) {
    public static WorkflowExecutionResult assistant(String workflowType, String summary, Map<String, Object> output) {
        return new WorkflowExecutionResult(
                summary,
                summary,
                workflowType + "-result",
                "TEXT_RESPONSE",
                summary,
                output
        );
    }

    public static WorkflowExecutionResult knowledge(String summary, Map<String, Object> output) {
        return new WorkflowExecutionResult(
                summary,
                summary,
                "knowledge-query-result",
                "KNOWLEDGE_RESULT",
                summary,
                output
        );
    }

    public static WorkflowExecutionResult artifact(String summary, Map<String, Object> output) {
        return new WorkflowExecutionResult(
                summary,
                summary,
                "artifact-processing-result",
                "TEXT_ARTIFACT",
                summary,
                output
        );
    }
}
