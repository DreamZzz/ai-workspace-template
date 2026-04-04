package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WorkflowRuntimeIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String workflowRuntimeMode;

    public WorkflowRuntimeIntegrationContributor(
            @Value("${app.workflow.runtime.mode:in-process}") String workflowRuntimeMode
    ) {
        this.workflowRuntimeMode = workflowRuntimeMode;
    }

    @Override
    public int getOrder() {
        return 40;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        return descriptor(
                "workflow-runtime",
                workflowRuntimeMode,
                workflowRuntimeMode,
                true,
                true,
                "当前首版运行时采用持久化事件 + in-process async。"
        );
    }
}
