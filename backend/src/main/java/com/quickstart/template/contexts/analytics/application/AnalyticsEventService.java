package com.quickstart.template.contexts.analytics.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsEventBatchRequest;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsEventRequest;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsIngestResponseDTO;
import com.quickstart.template.platform.provider.analytics.AnalyticsEvent;
import com.quickstart.template.platform.provider.analytics.AnalyticsSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsEventService {
    private static final Logger log = LoggerFactory.getLogger(AnalyticsEventService.class);

    private final AnalyticsSender analyticsSender;

    public AnalyticsEventService(AnalyticsSender analyticsSender) {
        this.analyticsSender = analyticsSender;
    }

    public AnalyticsIngestResponseDTO ingest(User user, AnalyticsEventRequest request) {
        AnalyticsEvent event = toEvent(user, request);

        try {
            analyticsSender.track(event);
        } catch (Exception exception) {
            log.warn("[analytics] sender {} failed for event {}: {}", analyticsSender.providerName(), event.eventName(), exception.getMessage());
        }

        return response(1);
    }

    public AnalyticsIngestResponseDTO ingestBatch(User user, AnalyticsEventBatchRequest request) {
        List<AnalyticsEvent> events = request.getEvents().stream()
                .map(eventRequest -> toEvent(user, eventRequest))
                .toList();

        try {
            analyticsSender.trackBatch(events);
        } catch (Exception exception) {
            log.warn("[analytics] sender {} failed for batch size {}: {}", analyticsSender.providerName(), events.size(), exception.getMessage());
        }

        return response(events.size());
    }

    public void recordInternal(String eventName, String userId, Map<String, Object> properties) {
        try {
            analyticsSender.track(new AnalyticsEvent(
                    eventName,
                    userId,
                    properties == null ? Map.of() : properties,
                    LocalDateTime.now()
            ));
        } catch (Exception exception) {
            log.warn("[analytics] sender {} failed for internal event {}: {}", analyticsSender.providerName(), eventName, exception.getMessage());
        }
    }

    private AnalyticsIngestResponseDTO response(int acceptedCount) {
        AnalyticsIngestResponseDTO response = new AnalyticsIngestResponseDTO();
        response.setMessage("accepted");
        response.setAcceptedCount(acceptedCount);
        response.setProviderName(analyticsSender.providerName());
        return response;
    }

    private AnalyticsEvent toEvent(User user, AnalyticsEventRequest request) {
        String userId = request.getUserId();
        if ((userId == null || userId.isBlank()) && user != null && user.getId() != null) {
            userId = String.valueOf(user.getId());
        }

        Map<String, Object> properties = request.getProperties() == null ? Map.of() : request.getProperties();
        LocalDateTime occurredAt = request.getOccurredAt() == null ? LocalDateTime.now() : request.getOccurredAt();
        return new AnalyticsEvent(request.getEventName(), userId, properties, occurredAt);
    }
}
