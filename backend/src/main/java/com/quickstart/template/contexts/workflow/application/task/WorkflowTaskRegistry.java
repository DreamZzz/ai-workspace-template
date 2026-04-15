package com.quickstart.template.contexts.workflow.application.task;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class WorkflowTaskRegistry {
    private final Map<String, WorkflowTaskAdapter> adapters;

    public WorkflowTaskRegistry(List<WorkflowTaskAdapter> adapters) {
        this.adapters = new LinkedHashMap<>();
        for (WorkflowTaskAdapter adapter : adapters) {
            this.adapters.put(adapter.getTaskType().trim().toLowerCase(Locale.ROOT), adapter);
        }
    }

    public WorkflowTaskAdapter resolve(String taskType) {
        WorkflowTaskAdapter adapter = adapters.get(taskType == null ? null : taskType.trim().toLowerCase(Locale.ROOT));
        if (adapter == null) {
            throw new IllegalArgumentException("Unsupported workflow task type: " + taskType);
        }
        return adapter;
    }
}
