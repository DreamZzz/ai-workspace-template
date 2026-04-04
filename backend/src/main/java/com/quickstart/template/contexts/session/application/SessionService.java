package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.session.api.dto.CreateSessionRequest;
import com.quickstart.template.contexts.session.api.dto.SessionDTO;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SessionService {
    private final SessionCommandService sessionCommandService;
    private final SessionQueryService sessionQueryService;
    private final SessionEntryAppender sessionEntryAppender;

    public SessionService(
            SessionCommandService sessionCommandService,
            SessionQueryService sessionQueryService,
            SessionEntryAppender sessionEntryAppender
    ) {
        this.sessionCommandService = sessionCommandService;
        this.sessionQueryService = sessionQueryService;
        this.sessionEntryAppender = sessionEntryAppender;
    }

    @Transactional
    public SessionDTO createSession(User user, CreateSessionRequest request) {
        return sessionCommandService.createSession(user, request);
    }

    @Transactional(readOnly = true)
    public List<SessionDTO> listSessions(User user) {
        return sessionQueryService.listSessions(user);
    }

    @Transactional(readOnly = true)
    public Optional<WorkspaceSession> findOwnedSession(Long sessionId, Long userId) {
        return sessionQueryService.findOwnedSession(sessionId, userId);
    }

    @Transactional(readOnly = true)
    public Optional<SessionDTO> getSessionDetail(Long sessionId, Long userId) {
        return sessionQueryService.getSessionDetail(sessionId, userId);
    }

    @Transactional
    public void appendUserEntry(WorkspaceSession session, String content, String metadataJson) {
        sessionEntryAppender.appendUserEntry(session, content, metadataJson);
    }

    @Transactional
    public void appendAssistantEntry(WorkspaceSession session, String content, String metadataJson) {
        sessionEntryAppender.appendAssistantEntry(session, content, metadataJson);
    }
}
