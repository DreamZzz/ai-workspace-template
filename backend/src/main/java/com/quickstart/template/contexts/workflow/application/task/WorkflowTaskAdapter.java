package com.quickstart.template.contexts.workflow.application.task;

import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.domain.WorkflowTask;

import java.util.Map;

public interface WorkflowTaskAdapter {
    String getTaskType();

    String getProviderName();

    WorkflowTaskSubmission submit(WorkflowRun run, Map<String, Object> input, String inputText);

    WorkflowTaskPollResult poll(WorkflowTask task, WorkflowRun run, Map<String, Object> input, String inputText);
}
