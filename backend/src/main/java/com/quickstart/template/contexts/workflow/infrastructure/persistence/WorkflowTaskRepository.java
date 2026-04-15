package com.quickstart.template.contexts.workflow.infrastructure.persistence;

import com.quickstart.template.contexts.workflow.domain.WorkflowTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> {
    List<WorkflowTask> findAllByRunIdOrderByCreatedAtAsc(Long runId);

    Optional<WorkflowTask> findTopByRunIdOrderByCreatedAtDesc(Long runId);

    long countByTaskState(String taskState);
}
