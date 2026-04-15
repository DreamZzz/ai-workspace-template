package com.quickstart.template.contexts.workflow.application.intent;

import com.quickstart.template.contexts.workflow.application.WorkflowPayloadCodec;
import com.quickstart.template.contexts.workflow.application.template.WorkflowTemplateRegistry;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

@Service
public class WorkflowIntentRouter {
    private final WorkflowPayloadCodec workflowPayloadCodec;
    private final WorkflowClarificationPolicy workflowClarificationPolicy;
    private final WorkflowTemplateRegistry workflowTemplateRegistry;

    public WorkflowIntentRouter(
            WorkflowPayloadCodec workflowPayloadCodec,
            WorkflowClarificationPolicy workflowClarificationPolicy,
            WorkflowTemplateRegistry workflowTemplateRegistry
    ) {
        this.workflowPayloadCodec = workflowPayloadCodec;
        this.workflowClarificationPolicy = workflowClarificationPolicy;
        this.workflowTemplateRegistry = workflowTemplateRegistry;
    }

    public WorkflowIntentAnalysis analyze(String requestedWorkflowType, Map<String, Object> rawInput) {
        Map<String, Object> normalizedInput = workflowPayloadCodec.sanitizeInput(rawInput);
        String normalizedText = workflowPayloadCodec.extractInputText(normalizedInput);
        String normalizedRequestedType = workflowTemplateRegistry.normalizeWorkflowType(requestedWorkflowType);

        if (normalizedText == null || normalizedText.isBlank()) {
            return new WorkflowIntentAnalysis(
                    "CLARIFY",
                    "",
                    normalizedInput,
                    normalizedRequestedType,
                    workflowClarificationPolicy.buildMissingInputQuestion(),
                    true,
                    true,
                    null
            );
        }

        String suggestedWorkflowType = resolveSuggestedWorkflowType(normalizedRequestedType, normalizedText);
        boolean requiresConfirmation = shouldClarify(normalizedRequestedType, suggestedWorkflowType, normalizedText);
        String clarificationQuestion = requiresConfirmation
                ? workflowClarificationPolicy.buildAmbiguousIntentQuestion(suggestedWorkflowType)
                : null;

        return new WorkflowIntentAnalysis(
                requiresConfirmation ? "CLARIFY" : "PROCEED",
                normalizedText,
                normalizedInput,
                suggestedWorkflowType,
                clarificationQuestion,
                requiresConfirmation,
                true,
                null
        );
    }

    private boolean shouldClarify(String requestedWorkflowType, String suggestedWorkflowType, String normalizedText) {
        if (!requestedWorkflowType.equalsIgnoreCase(suggestedWorkflowType)) {
            return true;
        }

        String lower = normalizedText.toLowerCase(Locale.ROOT);
        return lower.length() <= 2
                || lower.equals("help")
                || lower.equals("文档")
                || lower.equals("资料")
                || lower.equals("文件");
    }

    private String resolveSuggestedWorkflowType(String requestedWorkflowType, String normalizedText) {
        String lower = normalizedText.toLowerCase(Locale.ROOT);
        if (containsAny(lower, "knowledge", "docs", "document", "source", "reference", "资料", "知识", "检索", "搜索")) {
            return "knowledge-query";
        }
        if (containsAny(lower, "artifact", "file", "process", "generate", "export", "output", "产物", "文件", "生成", "导出")) {
            if (containsAny(lower, "async", "long", "batch", "queue", "video", "image", "media", "异步", "批量", "长任务", "图片", "视频")) {
                return "async-artifact-generation";
            }
            return "artifact-processing";
        }
        if (containsAny(lower, "?", "how", "why", "what", "help", "ask", "解释", "怎么", "如何", "为什么", "问")) {
            return "assistant-chat";
        }
        return requestedWorkflowType;
    }

    private boolean containsAny(String input, String... candidates) {
        for (String candidate : candidates) {
            if (input.contains(candidate.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }
}
