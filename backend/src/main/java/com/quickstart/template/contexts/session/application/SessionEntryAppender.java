package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.session.domain.SessionEntry;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.session.infrastructure.persistence.SessionEntryRepository;
import com.quickstart.template.contexts.session.infrastructure.persistence.WorkspaceSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SessionEntryAppender {
    private final SessionEntryRepository sessionEntryRepository;
    private final WorkspaceSessionRepository sessionRepository;
    private final SessionPreviewPolicy sessionPreviewPolicy;

    public SessionEntryAppender(
            SessionEntryRepository sessionEntryRepository,
            WorkspaceSessionRepository sessionRepository,
            SessionPreviewPolicy sessionPreviewPolicy
    ) {
        this.sessionEntryRepository = sessionEntryRepository;
        this.sessionRepository = sessionRepository;
        this.sessionPreviewPolicy = sessionPreviewPolicy;
    }

    @Transactional
    public void appendUserEntry(WorkspaceSession session, String content, String metadataJson) {
        appendEntry(session, "user", content, metadataJson);
    }

    @Transactional
    public void appendAssistantEntry(WorkspaceSession session, String content, String metadataJson) {
        appendEntry(session, "assistant", content, metadataJson);
    }

    @Transactional
    public void touchSessionWithoutEntry(WorkspaceSession session) {
        session.setLastActivityAt(LocalDateTime.now());
        sessionRepository.save(session);
    }

    private void appendEntry(WorkspaceSession session, String role, String content, String metadataJson) {
        SessionEntry entry = new SessionEntry();
        entry.setSession(session);
        entry.setRole(role);
        entry.setContent(content);
        entry.setMetadataJson(metadataJson);
        sessionEntryRepository.save(entry);
        session.setLastEntryPreview(sessionPreviewPolicy.toPreview(content));
        session.setLastActivityAt(LocalDateTime.now());
        sessionRepository.save(session);
    }
}
