package com.quickstart.template.contexts.entitlement.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.entitlement.application.EntitlementService;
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
@RequestMapping("/api/v1/entitlements")
@PreAuthorize("isAuthenticated()")
public class EntitlementController {
    private final CurrentUserService currentUserService;
    private final EntitlementService entitlementService;

    public EntitlementController(
            CurrentUserService currentUserService,
            EntitlementService entitlementService
    ) {
        this.currentUserService = currentUserService;
        this.entitlementService = entitlementService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyEntitlement() {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        return ResponseEntity.ok(entitlementService.getStatusForUser(currentUser.get()));
    }
}
