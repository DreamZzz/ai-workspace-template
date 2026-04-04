package com.quickstart.template.contexts.workflow.application.template;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ArtifactProcessingWorkflowTemplate implements WorkflowExecutionTemplate {
    @Override
    public String getWorkflowType() {
        return "artifact-processing";
    }

    @Override
    public WorkflowExecutionResult execute(WorkflowExecutionContext context) {
        String inputText = context.inputText();
        String summary = (inputText == null || inputText.isBlank())
                ? "Artifact processing completed."
                : "Processed artifact content: " + inputText;

        return WorkflowExecutionResult.artifact(summary, Map.of("artifactType", "TEXT_ARTIFACT"));
    }
}
