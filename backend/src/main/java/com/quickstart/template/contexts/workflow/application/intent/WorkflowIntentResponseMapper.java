package com.quickstart.template.contexts.workflow.application.intent;

import com.quickstart.template.contexts.workflow.api.dto.WorkflowIntentAnalysisDTO;
import org.springframework.stereotype.Component;

@Component
public class WorkflowIntentResponseMapper {
    public WorkflowIntentAnalysisDTO toDto(WorkflowIntentAnalysis analysis) {
        WorkflowIntentAnalysisDTO dto = new WorkflowIntentAnalysisDTO();
        dto.setDecision(analysis.decision());
        dto.setNormalizedInput(analysis.normalizedInput());
        dto.setNormalizedText(analysis.normalizedText());
        dto.setSuggestedWorkflowType(analysis.suggestedWorkflowType());
        dto.setClarificationQuestion(analysis.clarificationQuestion());
        dto.setRequiresConfirmation(analysis.requiresConfirmation());
        dto.setAllowed(analysis.allowed());
        dto.setBlockingReason(analysis.blockingReason());
        return dto;
    }
}
