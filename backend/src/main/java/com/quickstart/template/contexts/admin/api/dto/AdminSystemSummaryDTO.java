package com.quickstart.template.contexts.admin.api.dto;

import java.time.LocalDateTime;

public class AdminSystemSummaryDTO {
    private LocalDateTime generatedAt;
    private Long totalUsers;
    private Long totalWorkspaces;
    private Long totalSessions;
    private Long totalRuns;
    private Long totalArtifacts;
    private Long totalKnowledgeSources;
    private Integer configuredIntegrationCount;
    private Integer healthyIntegrationCount;
    private Integer integrationCount;
    private String workflowRuntimeMode;
    private String analyticsProvider;
    private String analyticsMode;
    private Long totalWorkflowTasks;
    private Long failedWorkflowTaskCount;
    private Long quotaBlockedCount;
    private Integer defaultDailyQuota;
    private Integer defaultInitialCredits;

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Long getTotalWorkspaces() {
        return totalWorkspaces;
    }

    public void setTotalWorkspaces(Long totalWorkspaces) {
        this.totalWorkspaces = totalWorkspaces;
    }

    public Long getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(Long totalSessions) {
        this.totalSessions = totalSessions;
    }

    public Long getTotalRuns() {
        return totalRuns;
    }

    public void setTotalRuns(Long totalRuns) {
        this.totalRuns = totalRuns;
    }

    public Long getTotalArtifacts() {
        return totalArtifacts;
    }

    public void setTotalArtifacts(Long totalArtifacts) {
        this.totalArtifacts = totalArtifacts;
    }

    public Long getTotalKnowledgeSources() {
        return totalKnowledgeSources;
    }

    public void setTotalKnowledgeSources(Long totalKnowledgeSources) {
        this.totalKnowledgeSources = totalKnowledgeSources;
    }

    public Integer getConfiguredIntegrationCount() {
        return configuredIntegrationCount;
    }

    public void setConfiguredIntegrationCount(Integer configuredIntegrationCount) {
        this.configuredIntegrationCount = configuredIntegrationCount;
    }

    public Integer getHealthyIntegrationCount() {
        return healthyIntegrationCount;
    }

    public void setHealthyIntegrationCount(Integer healthyIntegrationCount) {
        this.healthyIntegrationCount = healthyIntegrationCount;
    }

    public Integer getIntegrationCount() {
        return integrationCount;
    }

    public void setIntegrationCount(Integer integrationCount) {
        this.integrationCount = integrationCount;
    }

    public String getWorkflowRuntimeMode() {
        return workflowRuntimeMode;
    }

    public void setWorkflowRuntimeMode(String workflowRuntimeMode) {
        this.workflowRuntimeMode = workflowRuntimeMode;
    }

    public String getAnalyticsProvider() {
        return analyticsProvider;
    }

    public void setAnalyticsProvider(String analyticsProvider) {
        this.analyticsProvider = analyticsProvider;
    }

    public String getAnalyticsMode() {
        return analyticsMode;
    }

    public void setAnalyticsMode(String analyticsMode) {
        this.analyticsMode = analyticsMode;
    }

    public Long getTotalWorkflowTasks() {
        return totalWorkflowTasks;
    }

    public void setTotalWorkflowTasks(Long totalWorkflowTasks) {
        this.totalWorkflowTasks = totalWorkflowTasks;
    }

    public Long getFailedWorkflowTaskCount() {
        return failedWorkflowTaskCount;
    }

    public void setFailedWorkflowTaskCount(Long failedWorkflowTaskCount) {
        this.failedWorkflowTaskCount = failedWorkflowTaskCount;
    }

    public Long getQuotaBlockedCount() {
        return quotaBlockedCount;
    }

    public void setQuotaBlockedCount(Long quotaBlockedCount) {
        this.quotaBlockedCount = quotaBlockedCount;
    }

    public Integer getDefaultDailyQuota() {
        return defaultDailyQuota;
    }

    public void setDefaultDailyQuota(Integer defaultDailyQuota) {
        this.defaultDailyQuota = defaultDailyQuota;
    }

    public Integer getDefaultInitialCredits() {
        return defaultInitialCredits;
    }

    public void setDefaultInitialCredits(Integer defaultInitialCredits) {
        this.defaultInitialCredits = defaultInitialCredits;
    }
}
