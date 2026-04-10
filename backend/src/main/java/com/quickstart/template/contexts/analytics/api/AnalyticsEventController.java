package com.quickstart.template.contexts.analytics.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsEventBatchRequest;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsEventRequest;
import com.quickstart.template.contexts.analytics.application.AnalyticsEventService;
import com.quickstart.template.platform.security.CurrentUserService;
import com.quickstart.template.shared.dto.MessageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/analytics")
@PreAuthorize("isAuthenticated()")
public class AnalyticsEventController {
    private final CurrentUserService currentUserService;
    private final AnalyticsEventService analyticsEventService;

    public AnalyticsEventController(
            CurrentUserService currentUserService,
            AnalyticsEventService analyticsEventService
    ) {
        this.currentUserService = currentUserService;
        this.analyticsEventService = analyticsEventService;
    }

    @PostMapping("/events")
    public ResponseEntity<?> ingest(@Valid @RequestBody AnalyticsEventRequest request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(analyticsEventService.ingest(currentUser.get(), request));
    }

    @PostMapping("/events/batch")
    public ResponseEntity<?> ingestBatch(@Valid @RequestBody AnalyticsEventBatchRequest request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(analyticsEventService.ingestBatch(currentUser.get(), request));
    }
}
