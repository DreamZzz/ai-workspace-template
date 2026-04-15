package com.quickstart.template.contexts.workflow.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.workflow.api.dto.AnalyzeWorkflowIntentRequest;
import com.quickstart.template.contexts.workflow.application.intent.WorkflowIntentAnalysis;
import com.quickstart.template.contexts.workflow.application.intent.WorkflowIntentRouter;
import com.quickstart.template.contexts.workflow.application.intent.WorkflowIntentResponseMapper;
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
@RequestMapping("/api/v1/workflows/intents")
@PreAuthorize("isAuthenticated()")
public class WorkflowIntentController {
    private final CurrentUserService currentUserService;
    private final WorkflowIntentRouter workflowIntentRouter;
    private final WorkflowIntentResponseMapper workflowIntentResponseMapper;

    public WorkflowIntentController(
            CurrentUserService currentUserService,
            WorkflowIntentRouter workflowIntentRouter,
            WorkflowIntentResponseMapper workflowIntentResponseMapper
    ) {
        this.currentUserService = currentUserService;
        this.workflowIntentRouter = workflowIntentRouter;
        this.workflowIntentResponseMapper = workflowIntentResponseMapper;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeIntent(@Valid @RequestBody AnalyzeWorkflowIntentRequest request) {
        Optional<User> currentUser = currentUserService.getCurrentUser();
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Authentication required"));
        }

        WorkflowIntentAnalysis analysis = workflowIntentRouter.analyze(request.getWorkflowType(), request.getInput());
        return ResponseEntity.ok(workflowIntentResponseMapper.toDto(analysis));
    }
}
