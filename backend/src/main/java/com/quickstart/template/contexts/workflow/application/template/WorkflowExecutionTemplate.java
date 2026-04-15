package com.quickstart.template.contexts.workflow.application.template;

public interface WorkflowExecutionTemplate {
    String getWorkflowType();

    default String getExecutionMode() {
        return "INLINE";
    }

    default boolean consumesQuota() {
        return false;
    }

    default String getTaskType() {
        return getWorkflowType();
    }

    WorkflowExecutionResult execute(WorkflowExecutionContext context);
}
