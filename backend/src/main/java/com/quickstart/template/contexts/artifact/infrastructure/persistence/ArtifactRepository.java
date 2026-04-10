package com.quickstart.template.contexts.artifact.infrastructure.persistence;

import com.quickstart.template.contexts.artifact.domain.Artifact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArtifactRepository extends JpaRepository<Artifact, Long> {
    List<Artifact> findAllByWorkspaceIdOrderByCreatedAtDesc(Long workspaceId);
    List<Artifact> findAllByWorkspaceIdAndUserIdOrderByCreatedAtDesc(Long workspaceId, Long userId);
    List<Artifact> findTop100ByOrderByCreatedAtDesc();

    List<Artifact> findAllByRunIdOrderByCreatedAtAsc(Long runId);

    java.util.Optional<Artifact> findByIdAndUserId(Long id, Long userId);
}
