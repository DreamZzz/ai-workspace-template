package com.quickstart.template.contexts.workflow.application.task;

public interface WorkflowTaskDispatcher {
    void dispatchAfterCommit(Long taskId);
}
