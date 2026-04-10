package com.quickstart.template.platform.provider.analytics;

import java.time.LocalDateTime;
import java.util.Map;

public record AnalyticsEvent(
        String eventName,
        String userId,
        Map<String, Object> properties,
        LocalDateTime occurredAt
) {
}
