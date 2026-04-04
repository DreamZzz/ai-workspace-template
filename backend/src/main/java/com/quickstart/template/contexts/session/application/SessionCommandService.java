package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.session.api.dto.CreateSessionRequest;
import com.quickstart.template.contexts.session.api.dto.SessionDTO;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.session.infrastructure.persistence.WorkspaceSessionRepository;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SessionCommandService {
    private final WorkspaceService workspaceService;
    private final WorkspaceSessionRepository sessionRepository;
    private final SessionEntryAppender sessionEntryAppender;
    private final SessionTitlePolicy sessionTitlePolicy;
    private final SessionQueryService sessionQueryService;
    private final SessionMapper sessionMapper;

    public SessionCommandService(
            WorkspaceService workspaceService,
            WorkspaceSessionRepository sessionRepository,
            SessionEntryAppender sessionEntryAppender,
            SessionTitlePolicy sessionTitlePolicy,
            SessionQueryService sessionQueryService,
            SessionMapper sessionMapper
    ) {
        this.workspaceService = workspaceService;
        this.sessionRepository = sessionRepository;
        this.sessionEntryAppender = sessionEntryAppender;
        this.sessionTitlePolicy = sessionTitlePolicy;
        this.sessionQueryService = sessionQueryService;
        this.sessionMapper = sessionMapper;
    }

    @Transactional
    public SessionDTO createSession(User user, CreateSessionRequest request) {
        Workspace workspace = workspaceService.getOrCreatePersonalWorkspace(user);

        WorkspaceSession session = new WorkspaceSession();
        session.setWorkspace(workspace);
        session.setOwner(user);
        session.setTitle(sessionTitlePolicy.resolveTitle(request));
        session.setStatus("ACTIVE");
        session.setLastActivityAt(LocalDateTime.now());
        WorkspaceSession savedSession = sessionRepository.save(session);

        if (request.getInitialMessage() != null && !request.getInitialMessage().isBlank()) {
            sessionEntryAppender.appendUserEntry(savedSession, request.getInitialMessage().trim(), null);
        } else {
            sessionEntryAppender.touchSessionWithoutEntry(savedSession);
        }

        return sessionMapper.toDto(savedSession, sessionQueryService.countMessages(savedSession.getId()));
    }
}
