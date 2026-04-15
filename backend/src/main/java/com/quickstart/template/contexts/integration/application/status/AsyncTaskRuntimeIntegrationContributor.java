package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AsyncTaskRuntimeIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String workflowRuntimeMode;
    private final String rabbitHost;

    public AsyncTaskRuntimeIntegrationContributor(
            @Value("${app.workflow.runtime.mode:in-process}") String workflowRuntimeMode,
            @Value("${spring.rabbitmq.host:}") String rabbitHost
    ) {
        this.workflowRuntimeMode = workflowRuntimeMode;
        this.rabbitHost = rabbitHost;
    }

    @Override
    public int getOrder() {
        return 45;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean queueMode = "queue".equalsIgnoreCase(workflowRuntimeMode);
        boolean configured = !queueMode || hasText(rabbitHost);
        boolean healthy = configured;
        String guidance = queueMode
                ? (configured ? "当前异步任务运行时将通过 queue 模式扩展。" : "queue 模式未配置 RabbitMQ，建议回退到 in-process。")
                : "当前异步任务运行时使用 in-process task dispatcher。";
        return descriptor("async-task-runtime", workflowRuntimeMode, workflowRuntimeMode, configured, healthy, guidance);
    }
}
