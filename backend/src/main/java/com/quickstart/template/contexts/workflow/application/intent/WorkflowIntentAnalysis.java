package com.quickstart.template.contexts.workflow.application.intent;

import java.util.Map;

public record WorkflowIntentAnalysis(
        String decision,
        String normalizedText,
        Map<String, Object> normalizedInput,
        String suggestedWorkflowType,
        String clarificationQuestion,
        boolean requiresConfirmation,
        boolean allowed,
        String blockingReason
) {
}
