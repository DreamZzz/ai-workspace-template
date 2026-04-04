package com.quickstart.template.contexts.workflow.application.runtime;

public interface WorkflowRuntimeDispatcher {
    void dispatchAfterCommit(Long runId);
}
