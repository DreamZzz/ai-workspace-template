package com.quickstart.template.contexts.workflow.api.dto;

import java.util.Map;

public class WorkflowIntentAnalysisDTO {
    private String decision;
    private Map<String, Object> normalizedInput;
    private String normalizedText;
    private String suggestedWorkflowType;
    private String clarificationQuestion;
    private Boolean requiresConfirmation;
    private Boolean allowed;
    private String blockingReason;

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public Map<String, Object> getNormalizedInput() {
        return normalizedInput;
    }

    public void setNormalizedInput(Map<String, Object> normalizedInput) {
        this.normalizedInput = normalizedInput;
    }

    public String getNormalizedText() {
        return normalizedText;
    }

    public void setNormalizedText(String normalizedText) {
        this.normalizedText = normalizedText;
    }

    public String getSuggestedWorkflowType() {
        return suggestedWorkflowType;
    }

    public void setSuggestedWorkflowType(String suggestedWorkflowType) {
        this.suggestedWorkflowType = suggestedWorkflowType;
    }

    public String getClarificationQuestion() {
        return clarificationQuestion;
    }

    public void setClarificationQuestion(String clarificationQuestion) {
        this.clarificationQuestion = clarificationQuestion;
    }

    public Boolean getRequiresConfirmation() {
        return requiresConfirmation;
    }

    public void setRequiresConfirmation(Boolean requiresConfirmation) {
        this.requiresConfirmation = requiresConfirmation;
    }

    public Boolean getAllowed() {
        return allowed;
    }

    public void setAllowed(Boolean allowed) {
        this.allowed = allowed;
    }

    public String getBlockingReason() {
        return blockingReason;
    }

    public void setBlockingReason(String blockingReason) {
        this.blockingReason = blockingReason;
    }
}
