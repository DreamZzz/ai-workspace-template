package com.quickstart.template.platform.provider.analytics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.analytics.provider", havingValue = "http")
public class HttpAnalyticsSender implements AnalyticsSender {
    private static final Logger log = LoggerFactory.getLogger(HttpAnalyticsSender.class);

    private final String endpoint;
    private final String apiKey;
    private final RestClient restClient;

    public HttpAnalyticsSender(
            @Value("${app.analytics.http.endpoint:}") String endpoint,
            @Value("${app.analytics.http.api-key:}") String apiKey
    ) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.restClient = RestClient.builder().build();
    }

    @Override
    public String providerName() {
        return "http";
    }

    @Override
    public void track(AnalyticsEvent event) {
        if (event == null || event.eventName() == null || event.eventName().isBlank()) {
            return;
        }
        if (endpoint == null || endpoint.isBlank()) {
            log.warn("[analytics] http endpoint missing, skipping single event {}", event.eventName());
            return;
        }

        post(Map.of("events", List.of(toPayload(event))));
    }

    @Override
    public void trackBatch(List<AnalyticsEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        if (endpoint == null || endpoint.isBlank()) {
            log.warn("[analytics] http endpoint missing, skipping batch of {} events", events.size());
            return;
        }

        List<Map<String, Object>> payload = events.stream()
                .filter(event -> event != null && event.eventName() != null && !event.eventName().isBlank())
                .map(this::toPayload)
                .toList();

        if (payload.isEmpty()) {
            return;
        }

        post(Map.of("events", payload));
    }

    private Map<String, Object> toPayload(AnalyticsEvent event) {
        return Map.of(
                "eventName", event.eventName(),
                "userId", event.userId() == null ? "" : event.userId(),
                "properties", event.properties() == null ? Map.of() : event.properties(),
                "occurredAt", event.occurredAt() == null ? "" : event.occurredAt().toString()
        );
    }

    private void post(Map<String, Object> payload) {
        try {
            restClient.post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .headers(headers -> {
                        if (apiKey != null && !apiKey.isBlank()) {
                            headers.setBearerAuth(apiKey);
                        }
                    })
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception exception) {
            log.warn("[analytics] http delivery failed: {}", exception.getMessage());
        }
    }
}
