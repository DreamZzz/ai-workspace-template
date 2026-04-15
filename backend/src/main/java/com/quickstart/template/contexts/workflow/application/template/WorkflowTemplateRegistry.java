package com.quickstart.template.contexts.workflow.application.template;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class WorkflowTemplateRegistry {
    private final Map<String, WorkflowExecutionTemplate> templatesByType;
    private final WorkflowExecutionTemplate defaultTemplate;

    public WorkflowTemplateRegistry(List<WorkflowExecutionTemplate> templates) {
        this.templatesByType = new LinkedHashMap<>();
        for (WorkflowExecutionTemplate template : templates) {
            templatesByType.put(template.getWorkflowType().trim().toLowerCase(Locale.ROOT), template);
        }
        this.defaultTemplate = templatesByType.getOrDefault(
                "assistant-chat",
                templates.isEmpty() ? null : templates.get(0)
        );
    }

    public String normalizeWorkflowType(String workflowType) {
        if (workflowType == null || workflowType.isBlank()) {
            return defaultTemplate == null ? "assistant-chat" : defaultTemplate.getWorkflowType();
        }
        String normalized = workflowType.trim().toLowerCase(Locale.ROOT);
        if (templatesByType.containsKey(normalized)) {
            return normalized;
        }
        return defaultTemplate == null ? normalized : defaultTemplate.getWorkflowType();
    }

    public WorkflowExecutionTemplate resolveForExecution(String workflowType) {
        String normalized = normalizeWorkflowType(workflowType);
        return templatesByType.getOrDefault(normalized, defaultTemplate);
    }

    public boolean consumesQuota(String workflowType) {
        return resolveForExecution(workflowType).consumesQuota();
    }
}
