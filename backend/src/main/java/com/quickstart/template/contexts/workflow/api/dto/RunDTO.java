package com.quickstart.template.contexts.workflow.api.dto;

import com.quickstart.template.contexts.artifact.api.dto.ArtifactDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RunDTO {
    private Long id;
    private Long workspaceId;
    private Long sessionId;
    private String workflowType;
    private String status;
    private Map<String, Object> input;
    private String summary;
    private String error;
    private String executionMode;
    private String taskState;
    private String requestId;
    private String phase;
    private String blockingReason;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<RunEventDTO> events = new ArrayList<>();
    private List<ArtifactDTO> artifacts = new ArrayList<>();

    public RunDTO() {
    }

    public RunDTO(
            Long id,
            Long workspaceId,
            Long sessionId,
            String workflowType,
            String status,
            Map<String, Object> input,
            String summary,
            String error,
            String executionMode,
            String taskState,
            String requestId,
            String phase,
            String blockingReason,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.sessionId = sessionId;
        this.workflowType = workflowType;
        this.status = status;
        this.input = input;
        this.summary = summary;
        this.error = error;
        this.executionMode = executionMode;
        this.taskState = taskState;
        this.requestId = requestId;
        this.phase = phase;
        this.blockingReason = blockingReason;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(Long workspaceId) {
        this.workspaceId = workspaceId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(String workflowType) {
        this.workflowType = workflowType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, Object> getInput() {
        return input;
    }

    public void setInput(Map<String, Object> input) {
        this.input = input;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public String getExecutionMode() {
        return executionMode;
    }

    public void setExecutionMode(String executionMode) {
        this.executionMode = executionMode;
    }

    public String getTaskState() {
        return taskState;
    }

    public void setTaskState(String taskState) {
        this.taskState = taskState;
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

    public String getBlockingReason() {
        return blockingReason;
    }

    public void setBlockingReason(String blockingReason) {
        this.blockingReason = blockingReason;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<RunEventDTO> getEvents() {
        return events;
    }

    public void setEvents(List<RunEventDTO> events) {
        this.events = events;
    }

    public List<ArtifactDTO> getArtifacts() {
        return artifacts;
    }

    public void setArtifacts(List<ArtifactDTO> artifacts) {
        this.artifacts = artifacts;
    }
}
