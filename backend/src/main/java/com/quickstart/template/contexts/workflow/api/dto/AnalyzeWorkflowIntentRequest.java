package com.quickstart.template.contexts.workflow.api.dto;

import java.util.Map;

public class AnalyzeWorkflowIntentRequest {
    private String workflowType;
    private Map<String, Object> input;

    public String getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(String workflowType) {
        this.workflowType = workflowType;
    }

    public Map<String, Object> getInput() {
        return input;
    }

    public void setInput(Map<String, Object> input) {
        this.input = input;
    }
}
