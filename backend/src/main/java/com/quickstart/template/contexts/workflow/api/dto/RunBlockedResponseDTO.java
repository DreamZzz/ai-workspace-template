package com.quickstart.template.contexts.workflow.api.dto;

public class RunBlockedResponseDTO {
    private String message;
    private String blockingReason;
    private Long workspaceId;
    private Integer dailyQuota;
    private Integer usedToday;
    private Integer freeRemaining;
    private Integer creditBalance;
    private Boolean allowed;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getBlockingReason() {
        return blockingReason;
    }

    public void setBlockingReason(String blockingReason) {
        this.blockingReason = blockingReason;
    }

    public Long getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(Long workspaceId) {
        this.workspaceId = workspaceId;
    }

    public Integer getDailyQuota() {
        return dailyQuota;
    }

    public void setDailyQuota(Integer dailyQuota) {
        this.dailyQuota = dailyQuota;
    }

    public Integer getUsedToday() {
        return usedToday;
    }

    public void setUsedToday(Integer usedToday) {
        this.usedToday = usedToday;
    }

    public Integer getFreeRemaining() {
        return freeRemaining;
    }

    public void setFreeRemaining(Integer freeRemaining) {
        this.freeRemaining = freeRemaining;
    }

    public Integer getCreditBalance() {
        return creditBalance;
    }

    public void setCreditBalance(Integer creditBalance) {
        this.creditBalance = creditBalance;
    }

    public Boolean getAllowed() {
        return allowed;
    }

    public void setAllowed(Boolean allowed) {
        this.allowed = allowed;
    }
}
