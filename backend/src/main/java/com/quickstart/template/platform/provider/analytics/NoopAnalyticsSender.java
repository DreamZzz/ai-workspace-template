package com.quickstart.template.platform.provider.analytics;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.analytics.provider", havingValue = "noop")
public class NoopAnalyticsSender implements AnalyticsSender {
    @Override
    public String providerName() {
        return "noop";
    }

    @Override
    public void track(AnalyticsEvent event) {
        // Intentionally blank.
    }
}
