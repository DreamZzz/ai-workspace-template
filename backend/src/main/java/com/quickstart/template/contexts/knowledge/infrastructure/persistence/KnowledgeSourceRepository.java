package com.quickstart.template.contexts.knowledge.infrastructure.persistence;

import com.quickstart.template.contexts.knowledge.domain.KnowledgeSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeSourceRepository extends JpaRepository<KnowledgeSource, Long> {
    List<KnowledgeSource> findAllByWorkspaceIdOrderByUpdatedAtDesc(Long workspaceId);
    List<KnowledgeSource> findTop100ByOrderByUpdatedAtDesc();

    java.util.Optional<KnowledgeSource> findByIdAndUserId(Long id, Long userId);
}
