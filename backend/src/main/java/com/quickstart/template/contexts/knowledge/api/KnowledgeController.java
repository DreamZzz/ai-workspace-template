package com.quickstart.template.contexts.knowledge.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.knowledge.api.dto.CreateKnowledgeSourceRequestDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryRequestDTO;
import com.quickstart.template.contexts.knowledge.application.KnowledgeService;
import com.quickstart.template.platform.security.CurrentUserService;
import com.quickstart.template.shared.dto.MessageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/knowledge")
@PreAuthorize("isAuthenticated()")
public class KnowledgeController {
    private final CurrentUserService currentUserService;
    private final KnowledgeService knowledgeService;

    public KnowledgeController(CurrentUserService currentUserService, KnowledgeService knowledgeService) {
        this.currentUserService = currentUserService;
        this.knowledgeService = knowledgeService;
    }

    @GetMapping("/sources")
    public ResponseEntity<?> listSources() {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.ok(knowledgeService.listSources(currentUser.get()));
    }

    @PostMapping("/sources")
    public ResponseEntity<?> createSource(@Valid @RequestBody CreateKnowledgeSourceRequestDTO request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(knowledgeService.createSource(currentUser.get(), request));
    }

    @PostMapping("/query")
    public ResponseEntity<?> query(@Valid @RequestBody KnowledgeQueryRequestDTO request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.ok(knowledgeService.query(currentUser.get(), request));
    }
}
