package com.quickstart.template.contexts.workflow.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workflow.api.dto.CreateRunRequest;
import com.quickstart.template.contexts.workflow.api.dto.RunActionRequest;
import com.quickstart.template.contexts.workflow.api.dto.RunEventDTO;
import com.quickstart.template.contexts.workflow.application.WorkflowRunService;
import com.quickstart.template.contexts.entitlement.application.EntitlementBlockedException;
import com.quickstart.template.platform.security.CurrentUserService;
import com.quickstart.template.shared.dto.MessageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/runs")
@PreAuthorize("isAuthenticated()")
public class WorkflowRunController {
    private final CurrentUserService currentUserService;
    private final WorkflowRunService workflowRunService;

    public WorkflowRunController(CurrentUserService currentUserService, WorkflowRunService workflowRunService) {
        this.currentUserService = currentUserService;
        this.workflowRunService = workflowRunService;
    }

    @GetMapping
    public ResponseEntity<?> listRuns(@RequestParam(required = false) Long sessionId) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.ok(workflowRunService.listRuns(currentUser.get(), sessionId));
    }

    @PostMapping
    public ResponseEntity<?> createRun(@Valid @RequestBody CreateRunRequest request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(workflowRunService.createRun(currentUser.get(), request));
        } catch (EntitlementBlockedException exception) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(workflowRunService.toBlockedDto(exception));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse(exception.getMessage()));
        }
    }

    @GetMapping("/{runId}")
    public ResponseEntity<?> getRun(@PathVariable Long runId) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        return workflowRunService.getRun(currentUser.get(), runId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse("Run not found")));
    }

    @PostMapping("/{runId}/actions")
    public ResponseEntity<?> applyAction(@PathVariable Long runId, @Valid @RequestBody RunActionRequest request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        return workflowRunService.applyAction(currentUser.get(), runId, request)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse("Run not found")));
    }

    @GetMapping(value = "/{runId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamRun(@PathVariable Long runId) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        SseEmitter emitter = new SseEmitter(60_000L);

        if (currentUser.isEmpty()) {
            try {
                emitter.send(SseEmitter.event().name("error").data(new MessageResponse("Authentication required")));
            } catch (IOException ignored) {
            }
            emitter.complete();
            return emitter;
        }

        CompletableFuture.runAsync(() -> {
            Long lastEventId = null;
            int idleCycles = 0;
            try {
                while (idleCycles < 10) {
                    List<RunEventDTO> events = workflowRunService.listEventsSince(currentUser.get(), runId, lastEventId);
                    if (!events.isEmpty()) {
                        for (RunEventDTO event : events) {
                            emitter.send(SseEmitter.event().name(event.getType()).data(event, MediaType.APPLICATION_JSON));
                            lastEventId = event.getId();
                        }
                        idleCycles = 0;
                    } else {
                        idleCycles += 1;
                    }

                    if (workflowRunService.isTerminal(currentUser.get(), runId) && events.isEmpty()) {
                        emitter.complete();
                        return;
                    }

                    Thread.sleep(300L);
                }
                emitter.complete();
            } catch (Exception exception) {
                try {
                    emitter.send(SseEmitter.event().name("error")
                            .data(new MessageResponse(exception.getMessage()), MediaType.APPLICATION_JSON));
                } catch (IOException ignored) {
                }
                emitter.completeWithError(exception);
            }
        });

        return emitter;
    }
}
