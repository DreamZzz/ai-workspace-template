package com.quickstart.template.contexts.session.infrastructure.persistence;

import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkspaceSessionRepository extends JpaRepository<WorkspaceSession, Long> {
    List<WorkspaceSession> findAllByOwnerIdOrderByUpdatedAtDesc(Long ownerId);
    Optional<WorkspaceSession> findByIdAndOwnerId(Long id, Long ownerId);
}
