package com.quickstart.template.contexts.workflow.application;

import com.quickstart.template.contexts.workflow.api.dto.RunEventDTO;
import com.quickstart.template.contexts.workflow.domain.WorkflowEvent;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class WorkflowEventLogService {
    private final WorkflowEventRepository workflowEventRepository;
    private final WorkflowPayloadCodec workflowPayloadCodec;

    public WorkflowEventLogService(
            WorkflowEventRepository workflowEventRepository,
            WorkflowPayloadCodec workflowPayloadCodec
    ) {
        this.workflowEventRepository = workflowEventRepository;
        this.workflowPayloadCodec = workflowPayloadCodec;
    }

    @Transactional
    public WorkflowEvent appendEvent(
            WorkflowRun run,
            String type,
            String step,
            String status,
            String message,
            Map<String, Object> delta,
            Map<String, Object> output,
            String requestId,
            String phase,
            String taskState
    ) {
        WorkflowEvent event = new WorkflowEvent();
        event.setRun(run);
        event.setType(type);
        event.setStep(step);
        event.setStatus(status);
        event.setMessage(message);
        event.setDeltaJson(workflowPayloadCodec.writeJson(delta));
        event.setOutputJson(workflowPayloadCodec.writeJson(output));
        event.setRequestId(requestId);
        event.setPhase(phase);
        event.setTaskState(taskState);
        return workflowEventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<RunEventDTO> listEventDtos(Long runId) {
        return workflowEventRepository.findAllByRunIdOrderByIdAsc(runId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RunEventDTO> listEventDtosSince(Long runId, Long lastEventId) {
        List<WorkflowEvent> events = lastEventId == null
                ? workflowEventRepository.findAllByRunIdOrderByIdAsc(runId)
                : workflowEventRepository.findAllByRunIdAndIdGreaterThanOrderByIdAsc(runId, lastEventId);
        return events.stream().map(this::toDto).toList();
    }

    public RunEventDTO toDto(WorkflowEvent event) {
        return new RunEventDTO(
                event.getId(),
                event.getRun().getId(),
                event.getType(),
                event.getStep(),
                event.getStatus(),
                event.getMessage(),
                workflowPayloadCodec.readJsonMap(event.getDeltaJson()),
                workflowPayloadCodec.readJsonMap(event.getOutputJson()),
                event.getRequestId(),
                event.getPhase(),
                event.getTaskState(),
                event.getCreatedAt()
        );
    }
}
