package com.quickstart.template.contexts.workflow.application.template;

import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryResponseDTO;
import com.quickstart.template.contexts.knowledge.application.KnowledgeService;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class KnowledgeQueryWorkflowTemplate implements WorkflowExecutionTemplate {
    private final KnowledgeService knowledgeService;

    public KnowledgeQueryWorkflowTemplate(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @Override
    public String getWorkflowType() {
        return "knowledge-query";
    }

    @Override
    public WorkflowExecutionResult execute(WorkflowExecutionContext context) {
        KnowledgeQueryResponseDTO knowledge = knowledgeService.query(
                context.run().getWorkspace().getId(),
                context.inputText()
        );

        return WorkflowExecutionResult.knowledge(
                knowledge.getAnswer(),
                Map.of("matches", knowledge.getMatches().size())
        );
    }
}
