package com.quickstart.template.contexts.analytics.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

public class AnalyticsEventBatchRequest {
    @Valid
    @NotEmpty
    private List<AnalyticsEventRequest> events = new ArrayList<>();

    public List<AnalyticsEventRequest> getEvents() {
        return events;
    }

    public void setEvents(List<AnalyticsEventRequest> events) {
        this.events = events;
    }
}
