package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String analyticsProvider;
    private final String analyticsEndpoint;

    public AnalyticsIntegrationContributor(
            @Value("${app.analytics.provider:log}") String analyticsProvider,
            @Value("${app.analytics.http.endpoint:}") String analyticsEndpoint
    ) {
        this.analyticsProvider = analyticsProvider;
        this.analyticsEndpoint = analyticsEndpoint;
    }

    @Override
    public int getOrder() {
        return 35;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean noop = "noop".equalsIgnoreCase(analyticsProvider);
        boolean log = isLogLike(analyticsProvider);
        boolean http = "http".equalsIgnoreCase(analyticsProvider);
        boolean configured = noop || log || (http && hasText(analyticsEndpoint));
        boolean healthy = noop || log || configured;
        String mode = noop ? "disabled" : (http ? "real" : "mock");
        String guidance = log
                ? "当前 analytics 事件写入后端日志。"
                : (noop
                ? "analytics 当前关闭。"
                : (configured
                ? "当前 analytics 事件将转发到 HTTP endpoint。"
                : "如需启用 HTTP analytics，请配置 app.analytics.http.endpoint。"));
        return descriptor("analytics", analyticsProvider, mode, configured, healthy, guidance);
    }
}
