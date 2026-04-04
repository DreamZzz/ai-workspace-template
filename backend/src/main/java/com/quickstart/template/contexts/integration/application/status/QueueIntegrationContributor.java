package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class QueueIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String rabbitHost;

    public QueueIntegrationContributor(@Value("${spring.rabbitmq.host:}") String rabbitHost) {
        this.rabbitHost = rabbitHost;
    }

    @Override
    public int getOrder() {
        return 90;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean configured = hasText(rabbitHost);
        String mode = configured ? "real" : "disabled";
        return descriptor(
                "queue",
                "rabbitmq",
                mode,
                configured,
                configured,
                "如需队列/重试增强，请配置 RabbitMQ。"
        );
    }
}
