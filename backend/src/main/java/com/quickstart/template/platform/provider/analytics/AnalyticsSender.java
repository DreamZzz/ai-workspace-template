package com.quickstart.template.platform.provider.analytics;

import java.util.List;

public interface AnalyticsSender {
    String providerName();

    void track(AnalyticsEvent event);

    default void trackBatch(List<AnalyticsEvent> events) {
        if (events == null) {
            return;
        }
        for (AnalyticsEvent event : events) {
            if (event == null) {
                continue;
            }
            track(event);
        }
    }
}
