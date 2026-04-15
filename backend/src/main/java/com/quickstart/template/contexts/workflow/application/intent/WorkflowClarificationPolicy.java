package com.quickstart.template.contexts.workflow.application.intent;

import org.springframework.stereotype.Component;

@Component
public class WorkflowClarificationPolicy {
    public String buildMissingInputQuestion() {
        return "你希望我帮你完成什么任务？可以直接描述问题、资料检索需求，或需要生成的产物。";
    }

    public String buildAmbiguousIntentQuestion(String suggestedWorkflowType) {
        if ("knowledge-query".equalsIgnoreCase(suggestedWorkflowType)) {
            return "你更希望我直接检索现有知识资料，还是作为普通助手来处理这段输入？";
        }
        if ("artifact-processing".equalsIgnoreCase(suggestedWorkflowType)
                || "async-artifact-generation".equalsIgnoreCase(suggestedWorkflowType)) {
            return "你希望我把这段输入处理成产物，还是先按普通助手问答来执行？";
        }
        return "请确认这段输入要作为普通助手会话执行，还是切换到更具体的工作流？";
    }
}
