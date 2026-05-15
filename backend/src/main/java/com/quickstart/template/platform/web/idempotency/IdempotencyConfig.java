package com.quickstart.template.platform.web.idempotency;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.idempotency.enabled", havingValue = "true", matchIfMissing = true)
public class IdempotencyConfig {

    @Bean
    @ConditionalOnMissingBean(IdempotentRequestStore.class)
    public InMemoryIdempotentRequestStore inMemoryIdempotentRequestStore(
            @Value("${app.idempotency.in-memory.capacity:10000}") int capacity,
            @Value("${app.idempotency.default-ttl-seconds:300}") long defaultTtlSeconds
    ) {
        return new InMemoryIdempotentRequestStore(capacity, defaultTtlSeconds);
    }

    @Bean
    public IdempotencyKeyFilter idempotencyKeyFilter(
            IdempotentRequestStore store,
            @Value("${app.idempotency.enabled-paths:/api/v1/runs,/api/v1/sessions,/api/v1/auth/}") String enabledPaths,
            @Value("${app.idempotency.default-ttl-seconds:300}") long defaultTtlSeconds
    ) {
        return new IdempotencyKeyFilter(store, enabledPaths, defaultTtlSeconds);
    }
}
