package com.quickstart.template.contexts.workflow.api.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class RunEventDTO {
    private Long id;
    private Long runId;
    private String type;
    private String step;
    private String status;
    private String message;
    private Map<String, Object> delta;
    private Map<String, Object> output;
    private String requestId;
    private String phase;
    private String taskState;
    private LocalDateTime createdAt;

    public RunEventDTO() {
    }

    public RunEventDTO(
            Long id,
            Long runId,
            String type,
            String step,
            String status,
            String message,
            Map<String, Object> delta,
            Map<String, Object> output,
            String requestId,
            String phase,
            String taskState,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.runId = runId;
        this.type = type;
        this.step = step;
        this.status = status;
        this.message = message;
        this.delta = delta;
        this.output = output;
        this.requestId = requestId;
        this.phase = phase;
        this.taskState = taskState;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRunId() {
        return runId;
    }

    public void setRunId(Long runId) {
        this.runId = runId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStep() {
        return step;
    }

    public void setStep(String step) {
        this.step = step;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, Object> getDelta() {
        return delta;
    }

    public void setDelta(Map<String, Object> delta) {
        this.delta = delta;
    }

    public Map<String, Object> getOutput() {
        return output;
    }

    public void setOutput(Map<String, Object> output) {
        this.output = output;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getPhase() {
        return phase;
    }

    public void setPhase(String phase) {
        this.phase = phase;
    }

    public String getTaskState() {
        return taskState;
    }

    public void setTaskState(String taskState) {
        this.taskState = taskState;
    }
}
