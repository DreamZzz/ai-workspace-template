package com.quickstart.template.contexts.workflow.application.template;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class WorkflowTemplateRegistryTest {

    @Test
    @DisplayName("normalizeWorkflowType should default blank and unknown types to assistant-chat")
    void normalizeWorkflowType_ShouldDefaultBlankAndUnknownTypes() {
        WorkflowExecutionTemplate assistantTemplate = new StubWorkflowTemplate("assistant-chat");
        WorkflowExecutionTemplate knowledgeTemplate = new StubWorkflowTemplate("knowledge-query");
        WorkflowTemplateRegistry registry = new WorkflowTemplateRegistry(List.of(assistantTemplate, knowledgeTemplate));

        assertEquals("assistant-chat", registry.normalizeWorkflowType(null));
        assertEquals("assistant-chat", registry.normalizeWorkflowType("   "));
        assertEquals("knowledge-query", registry.normalizeWorkflowType(" Knowledge-Query "));
        assertEquals("assistant-chat", registry.normalizeWorkflowType("unknown-template"));
    }

    @Test
    @DisplayName("resolveForExecution should fall back to default template when type is unknown")
    void resolveForExecution_ShouldFallbackToDefaultTemplate() {
        WorkflowExecutionTemplate assistantTemplate = new StubWorkflowTemplate("assistant-chat");
        WorkflowExecutionTemplate artifactTemplate = new StubWorkflowTemplate("artifact-processing");
        WorkflowTemplateRegistry registry = new WorkflowTemplateRegistry(List.of(assistantTemplate, artifactTemplate));

        assertSame(assistantTemplate, registry.resolveForExecution("assistant-chat"));
        assertSame(assistantTemplate, registry.resolveForExecution("totally-unknown"));
    }

    private record StubWorkflowTemplate(String workflowType) implements WorkflowExecutionTemplate {
        @Override
        public String getWorkflowType() {
            return workflowType;
        }

        @Override
        public WorkflowExecutionResult execute(WorkflowExecutionContext context) {
            return WorkflowExecutionResult.assistant(workflowType, workflowType, java.util.Map.of());
        }
    }
}
