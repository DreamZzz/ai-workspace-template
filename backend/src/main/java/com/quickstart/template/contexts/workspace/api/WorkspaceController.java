package com.quickstart.template.contexts.workspace.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.platform.security.CurrentUserService;
import com.quickstart.template.shared.dto.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/workspaces")
@PreAuthorize("isAuthenticated()")
public class WorkspaceController {
    private final CurrentUserService currentUserService;
    private final WorkspaceService workspaceService;

    public WorkspaceController(CurrentUserService currentUserService, WorkspaceService workspaceService) {
        this.currentUserService = currentUserService;
        this.workspaceService = workspaceService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyWorkspace() {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        return ResponseEntity.ok(
                workspaceService.toDto(workspaceService.getOrCreatePersonalWorkspace(currentUser.get()))
        );
    }
}
