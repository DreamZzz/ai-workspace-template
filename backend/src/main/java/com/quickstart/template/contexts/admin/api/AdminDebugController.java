package com.quickstart.template.contexts.admin.api;

import com.quickstart.template.contexts.admin.application.AdminDebugService;
import com.quickstart.template.platform.admin.AdminAccessService;
import com.quickstart.template.shared.dto.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("isAuthenticated()")
public class AdminDebugController {
    private final AdminDebugService adminDebugService;
    private final AdminAccessService adminAccessService;

    public AdminDebugController(AdminDebugService adminDebugService, AdminAccessService adminAccessService) {
        this.adminDebugService = adminDebugService;
        this.adminAccessService = adminAccessService;
    }

    @GetMapping("/system/summary")
    public ResponseEntity<?> getSystemSummary(@RequestHeader(value = "X-Admin-Secret", required = false) String adminSecret) {
        ResponseEntity<MessageResponse> denied = forbidWhenUnauthorized(adminSecret);
        if (denied != null) {
            return denied;
        }
        return ResponseEntity.ok(adminDebugService.buildSystemSummary());
    }

    @GetMapping("/integrations/status")
    public ResponseEntity<?> listIntegrationStatuses(@RequestHeader(value = "X-Admin-Secret", required = false) String adminSecret) {
        ResponseEntity<MessageResponse> denied = forbidWhenUnauthorized(adminSecret);
        if (denied != null) {
            return denied;
        }
        return ResponseEntity.ok(adminDebugService.listIntegrationStatuses());
    }

    @GetMapping("/workflows/recent-runs")
    public ResponseEntity<?> listRecentRuns(
            @RequestHeader(value = "X-Admin-Secret", required = false) String adminSecret,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String triggerScenario
    ) {
        ResponseEntity<MessageResponse> denied = forbidWhenUnauthorized(adminSecret);
        if (denied != null) {
            return denied;
        }
        return ResponseEntity.ok(adminDebugService.listRecentRuns(normalizeLimit(limit), triggerScenario));
    }

    @GetMapping("/knowledge/sources")
    public ResponseEntity<?> listRecentKnowledgeSources(
            @RequestHeader(value = "X-Admin-Secret", required = false) String adminSecret,
            @RequestParam(defaultValue = "20") int limit
    ) {
        ResponseEntity<MessageResponse> denied = forbidWhenUnauthorized(adminSecret);
        if (denied != null) {
            return denied;
        }
        return ResponseEntity.ok(adminDebugService.listRecentKnowledgeSources(normalizeLimit(limit)));
    }

    @GetMapping("/artifacts/recent")
    public ResponseEntity<?> listRecentArtifacts(
            @RequestHeader(value = "X-Admin-Secret", required = false) String adminSecret,
            @RequestParam(defaultValue = "20") int limit
    ) {
        ResponseEntity<MessageResponse> denied = forbidWhenUnauthorized(adminSecret);
        if (denied != null) {
            return denied;
        }
        return ResponseEntity.ok(adminDebugService.listRecentArtifacts(normalizeLimit(limit)));
    }

    private ResponseEntity<MessageResponse> forbidWhenUnauthorized(String adminSecret) {
        if (!adminAccessService.hasAccess(adminSecret)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Admin access required"));
        }
        return null;
    }

    private int normalizeLimit(int limit) {
        if (limit <= 0) {
            return 20;
        }
        return Math.min(limit, 100);
    }
}
