package com.quickstart.template.contexts.workflow.application.template;

public interface WorkflowExecutionTemplate {
    String getWorkflowType();

    WorkflowExecutionResult execute(WorkflowExecutionContext context);
}
