package com.quickstart.template.contexts.artifact.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.artifact.application.ArtifactStorageException;
import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.platform.security.CurrentUserService;
import com.quickstart.template.shared.dto.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/artifacts")
@PreAuthorize("isAuthenticated()")
public class ArtifactController {
    private final CurrentUserService currentUserService;
    private final ArtifactService artifactService;

    public ArtifactController(CurrentUserService currentUserService, ArtifactService artifactService) {
        this.currentUserService = currentUserService;
        this.artifactService = artifactService;
    }

    @GetMapping
    public ResponseEntity<?> listArtifacts() {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }
        return ResponseEntity.ok(artifactService.listArtifacts(currentUser.get()));
    }

    @GetMapping("/{artifactId}")
    public ResponseEntity<?> getArtifact(@PathVariable Long artifactId) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        return artifactService.getArtifact(currentUser.get(), artifactId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Artifact not found")));
    }

    @GetMapping("/{artifactId}/content")
    public ResponseEntity<?> getArtifactContent(@PathVariable Long artifactId) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        try {
            return artifactService.getArtifactContent(currentUser.get(), artifactId)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new MessageResponse("Artifact not found")));
        } catch (ArtifactStorageException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(new MessageResponse(exception.getMessage()));
        }
    }
}
