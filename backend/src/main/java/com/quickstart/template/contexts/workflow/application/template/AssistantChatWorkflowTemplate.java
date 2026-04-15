package com.quickstart.template.contexts.workflow.application.template;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AssistantChatWorkflowTemplate implements WorkflowExecutionTemplate {
    @Override
    public String getWorkflowType() {
        return "assistant-chat";
    }

    @Override
    public boolean consumesQuota() {
        return true;
    }

    @Override
    public WorkflowExecutionResult execute(WorkflowExecutionContext context) {
        String inputText = context.inputText();
        String summary = (inputText == null || inputText.isBlank())
                ? "Assistant workflow completed."
                : "Assistant response: " + inputText;

        return WorkflowExecutionResult.assistant(
                getWorkflowType(),
                summary,
                Map.of("tokensEstimated", Math.max(summary.length() / 4, 1))
        );
    }
}
