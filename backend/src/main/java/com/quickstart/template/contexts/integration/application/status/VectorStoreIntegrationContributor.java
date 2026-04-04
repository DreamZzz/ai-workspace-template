package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VectorStoreIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String vectorProvider;

    public VectorStoreIntegrationContributor(
            @Value("${app.vector.provider:pgvector}") String vectorProvider
    ) {
        this.vectorProvider = vectorProvider;
    }

    @Override
    public int getOrder() {
        return 100;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        return descriptor(
                "vector-store",
                vectorProvider,
                vectorProvider,
                true,
                true,
                "首版默认声明 pgvector 能力位，数据库未启用扩展时回退普通检索。"
        );
    }
}
