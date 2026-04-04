package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.session.api.dto.SessionDTO;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.session.infrastructure.persistence.SessionEntryRepository;
import com.quickstart.template.contexts.session.infrastructure.persistence.WorkspaceSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SessionQueryService {
    private final WorkspaceSessionRepository sessionRepository;
    private final SessionEntryRepository sessionEntryRepository;
    private final SessionMapper sessionMapper;

    public SessionQueryService(
            WorkspaceSessionRepository sessionRepository,
            SessionEntryRepository sessionEntryRepository,
            SessionMapper sessionMapper
    ) {
        this.sessionRepository = sessionRepository;
        this.sessionEntryRepository = sessionEntryRepository;
        this.sessionMapper = sessionMapper;
    }

    @Transactional(readOnly = true)
    public List<SessionDTO> listSessions(User user) {
        return sessionRepository.findAllByOwnerIdOrderByUpdatedAtDesc(user.getId()).stream()
                .map(session -> sessionMapper.toDto(session, countMessages(session.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<WorkspaceSession> findOwnedSession(Long sessionId, Long userId) {
        return sessionRepository.findByIdAndOwnerId(sessionId, userId);
    }

    @Transactional(readOnly = true)
    public Optional<SessionDTO> getSessionDetail(Long sessionId, Long userId) {
        return sessionRepository.findByIdAndOwnerId(sessionId, userId)
                .map(session -> sessionMapper.toDetailDto(
                        session,
                        countMessages(session.getId()),
                        sessionEntryRepository.findAllBySessionIdOrderByCreatedAtAsc(sessionId)
                ));
    }

    @Transactional(readOnly = true)
    public long countMessages(Long sessionId) {
        return sessionEntryRepository.countBySessionId(sessionId);
    }
}
