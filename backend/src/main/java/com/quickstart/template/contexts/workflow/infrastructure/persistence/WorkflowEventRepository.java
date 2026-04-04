package com.quickstart.template.contexts.workflow.infrastructure.persistence;

import com.quickstart.template.contexts.workflow.domain.WorkflowEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowEventRepository extends JpaRepository<WorkflowEvent, Long> {
    List<WorkflowEvent> findAllByRunIdOrderByIdAsc(Long runId);
    List<WorkflowEvent> findAllByRunIdAndIdGreaterThanOrderByIdAsc(Long runId, Long id);
}
