package com.quickstart.template.contexts.session.infrastructure.persistence;

import com.quickstart.template.contexts.session.domain.SessionEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionEntryRepository extends JpaRepository<SessionEntry, Long> {
    List<SessionEntry> findAllBySessionIdOrderByCreatedAtAsc(Long sessionId);
    List<SessionEntry> findTop10BySessionIdOrderByCreatedAtDesc(Long sessionId);
    long countBySessionId(Long sessionId);
}
