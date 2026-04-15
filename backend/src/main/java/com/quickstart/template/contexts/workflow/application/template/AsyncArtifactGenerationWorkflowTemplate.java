package com.quickstart.template.contexts.workflow.application.template;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AsyncArtifactGenerationWorkflowTemplate implements WorkflowExecutionTemplate {
    @Override
    public String getWorkflowType() {
        return "async-artifact-generation";
    }

    @Override
    public String getExecutionMode() {
        return "ASYNC_TASK";
    }

    @Override
    public boolean consumesQuota() {
        return true;
    }

    @Override
    public String getTaskType() {
        return getWorkflowType();
    }

    @Override
    public WorkflowExecutionResult execute(WorkflowExecutionContext context) {
        String inputText = context.inputText();
        String summary = (inputText == null || inputText.isBlank())
                ? "Async artifact task queued."
                : "Queued async artifact generation for: " + inputText;
        return WorkflowExecutionResult.artifact(summary, Map.of("artifactType", "ASYNC_TEXT_ARTIFACT"));
    }
}
