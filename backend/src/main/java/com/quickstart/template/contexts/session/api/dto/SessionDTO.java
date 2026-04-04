package com.quickstart.template.contexts.session.api.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SessionDTO {
    private Long id;
    private Long workspaceId;
    private String title;
    private String status;
    private String lastEntryPreview;
    private long messageCount;
    private LocalDateTime lastActivityAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SessionMessageDTO> messages = new ArrayList<>();

    public SessionDTO() {
    }

    public SessionDTO(
            Long id,
            Long workspaceId,
            String title,
            String status,
            String lastEntryPreview,
            long messageCount,
            LocalDateTime lastActivityAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.title = title;
        this.status = status;
        this.lastEntryPreview = lastEntryPreview;
        this.messageCount = messageCount;
        this.lastActivityAt = lastActivityAt;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLastEntryPreview() {
        return lastEntryPreview;
    }

    public void setLastEntryPreview(String lastEntryPreview) {
        this.lastEntryPreview = lastEntryPreview;
    }

    public long getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(long messageCount) {
        this.messageCount = messageCount;
    }

    public LocalDateTime getLastActivityAt() {
        return lastActivityAt;
    }

    public void setLastActivityAt(LocalDateTime lastActivityAt) {
        this.lastActivityAt = lastActivityAt;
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

    public List<SessionMessageDTO> getMessages() {
        return messages;
    }

    public void setMessages(List<SessionMessageDTO> messages) {
        this.messages = messages;
    }
}
