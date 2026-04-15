package com.quickstart.template.contexts.workflow.infrastructure.persistence;

import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowRunRepository extends JpaRepository<WorkflowRun, Long> {
    List<WorkflowRun> findAllByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    List<WorkflowRun> findAllByOwnerIdAndSessionIdOrderByCreatedAtDesc(Long ownerId, Long sessionId);
    List<WorkflowRun> findTop100ByOrderByCreatedAtDesc();
    long countByTaskState(String taskState);
    Optional<WorkflowRun> findByIdAndOwnerId(Long id, Long ownerId);
}
