package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CacheIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String redisHost;

    public CacheIntegrationContributor(@Value("${spring.data.redis.host:}") String redisHost) {
        this.redisHost = redisHost;
    }

    @Override
    public int getOrder() {
        return 80;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean configured = hasText(redisHost);
        String mode = configured ? "real" : "disabled";
        return descriptor(
                "cache",
                "redis",
                mode,
                configured,
                configured,
                "如需缓存/限流增强，请配置 Redis。"
        );
    }
}
