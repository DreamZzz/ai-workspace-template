package com.quickstart.template.contexts.session.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.session.api.dto.CreateSessionRequest;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.platform.security.CurrentUserService;
import com.quickstart.template.shared.dto.MessageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/sessions")
@PreAuthorize("isAuthenticated()")
public class SessionController {
    private final CurrentUserService currentUserService;
    private final SessionService sessionService;

    public SessionController(CurrentUserService currentUserService, SessionService sessionService) {
        this.currentUserService = currentUserService;
        this.sessionService = sessionService;
    }

    @GetMapping
    public ResponseEntity<?> listSessions() {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.ok(sessionService.listSessions(currentUser.get()));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<?> getSession(@PathVariable Long sessionId) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return sessionService.getSessionDetail(sessionId, currentUser.get().getId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Session not found")));
    }

    @PostMapping
    public ResponseEntity<?> createSession(@Valid @RequestBody CreateSessionRequest request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(sessionService.createSession(currentUser.get(), request));
    }
}
