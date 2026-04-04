package com.quickstart.template.contexts.workflow.application.template;

import com.quickstart.template.contexts.workflow.domain.WorkflowRun;

import java.util.Map;

public record WorkflowExecutionContext(
        WorkflowRun run,
        Map<String, Object> input,
        String inputText
) {
}
