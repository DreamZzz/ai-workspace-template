package com.quickstart.template.contexts.workflow.application.intent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickstart.template.contexts.workflow.application.WorkflowPayloadCodec;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionContext;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionResult;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionTemplate;
import com.quickstart.template.contexts.workflow.application.template.WorkflowTemplateRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkflowIntentRouterTest {

    private final WorkflowIntentRouter router = new WorkflowIntentRouter(
            new WorkflowPayloadCodec(new ObjectMapper()),
            new WorkflowClarificationPolicy(),
            new WorkflowTemplateRegistry(List.of(
                    new StubWorkflowTemplate("assistant-chat"),
                    new StubWorkflowTemplate("knowledge-query"),
                    new StubWorkflowTemplate("artifact-processing"),
                    new StubWorkflowTemplate("async-artifact-generation")
            ))
    );

    @Test
    @DisplayName("analyze should clarify when input is empty")
    void analyze_ShouldClarifyWhenInputIsEmpty() {
        WorkflowIntentAnalysis analysis = router.analyze("assistant-chat", Map.of());

        assertEquals("CLARIFY", analysis.decision());
        assertTrue(analysis.requiresConfirmation());
        assertEquals("assistant-chat", analysis.suggestedWorkflowType());
        assertTrue(analysis.clarificationQuestion().contains("帮你完成什么任务"));
    }

    @Test
    @DisplayName("analyze should route knowledge-like input to knowledge-query")
    void analyze_ShouldSuggestKnowledgeQuery() {
        WorkflowIntentAnalysis analysis = router.analyze("assistant-chat", Map.of("text", "请检索知识库里的平台资料"));

        assertEquals("CLARIFY", analysis.decision());
        assertEquals("knowledge-query", analysis.suggestedWorkflowType());
        assertTrue(analysis.requiresConfirmation());
        assertTrue(analysis.clarificationQuestion().contains("检索现有知识资料"));
    }

    @Test
    @DisplayName("analyze should route async artifact intent when input mentions long-running media generation")
    void analyze_ShouldSuggestAsyncArtifactGeneration() {
        WorkflowIntentAnalysis analysis = router.analyze("assistant-chat", Map.of("message", "生成一个异步视频产物"));

        assertEquals("CLARIFY", analysis.decision());
        assertEquals("async-artifact-generation", analysis.suggestedWorkflowType());
        assertEquals("生成一个异步视频产物", analysis.normalizedText());
        assertEquals("生成一个异步视频产物", analysis.normalizedInput().get("text"));
    }

    @Test
    @DisplayName("analyze should proceed when explicit assistant input is unambiguous")
    void analyze_ShouldProceedWhenIntentIsClear() {
        WorkflowIntentAnalysis analysis = router.analyze("assistant-chat", Map.of("text", "请解释一下这套架构的运行方式"));

        assertEquals("PROCEED", analysis.decision());
        assertEquals("assistant-chat", analysis.suggestedWorkflowType());
        assertFalse(analysis.requiresConfirmation());
    }

    private record StubWorkflowTemplate(String workflowType) implements WorkflowExecutionTemplate {
        @Override
        public String getWorkflowType() {
            return workflowType;
        }

        @Override
        public WorkflowExecutionResult execute(WorkflowExecutionContext context) {
            return WorkflowExecutionResult.assistant(workflowType, workflowType, Map.of());
        }
    }
}
