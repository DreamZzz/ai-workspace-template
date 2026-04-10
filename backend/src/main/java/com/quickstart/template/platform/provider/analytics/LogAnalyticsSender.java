package com.quickstart.template.platform.provider.analytics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.analytics.provider", havingValue = "log", matchIfMissing = true)
public class LogAnalyticsSender implements AnalyticsSender {
    private static final Logger log = LoggerFactory.getLogger(LogAnalyticsSender.class);

    @Override
    public String providerName() {
        return "log";
    }

    @Override
    public void track(AnalyticsEvent event) {
        if (event == null || event.eventName() == null || event.eventName().isBlank()) {
            return;
        }

        log.info(
                "[analytics] event={} userId={} occurredAt={} properties={}",
                event.eventName(),
                event.userId(),
                event.occurredAt(),
                event.properties()
        );
    }
}
