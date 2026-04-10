package com.quickstart.template.contexts.analytics.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsEventBatchRequest;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsEventRequest;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsIngestResponseDTO;
import com.quickstart.template.platform.provider.analytics.AnalyticsEvent;
import com.quickstart.template.platform.provider.analytics.AnalyticsSender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnalyticsEventServiceTest {

    @Test
    @DisplayName("ingest should accept a single event even when sender fails")
    void ingest_ShouldSwallowSenderFailure() {
        AnalyticsSender sender = mock(AnalyticsSender.class);
        when(sender.providerName()).thenReturn("http");
        doThrow(new RuntimeException("downstream unavailable")).when(sender).track(any(AnalyticsEvent.class));

        AnalyticsEventService service = new AnalyticsEventService(sender);
        AnalyticsEventRequest request = new AnalyticsEventRequest();
        request.setEventName("workspace_open");
        request.setProperties(Map.of("screen", "workspace"));

        AnalyticsIngestResponseDTO response = service.ingest(buildUser(), request);

        assertThat(response.getMessage()).isEqualTo("accepted");
        assertThat(response.getAcceptedCount()).isEqualTo(1);
        assertThat(response.getProviderName()).isEqualTo("http");
    }

    @Test
    @DisplayName("ingestBatch should map requests and keep current user id fallback")
    void ingestBatch_ShouldMapRequests() {
        AnalyticsSender sender = mock(AnalyticsSender.class);
        when(sender.providerName()).thenReturn("log");

        AnalyticsEventService service = new AnalyticsEventService(sender);
        AnalyticsEventRequest event = new AnalyticsEventRequest();
        event.setEventName("run_complete");
        AnalyticsEventBatchRequest request = new AnalyticsEventBatchRequest();
        request.setEvents(List.of(event));

        AnalyticsIngestResponseDTO response = service.ingestBatch(buildUser(), request);

        verify(sender).trackBatch(any());
        assertThat(response.getAcceptedCount()).isEqualTo(1);
        assertThat(response.getProviderName()).isEqualTo("log");
    }

    private User buildUser() {
        User user = new User();
        user.setId(7L);
        user.setUsername("demo_guest");
        return user;
    }
}
