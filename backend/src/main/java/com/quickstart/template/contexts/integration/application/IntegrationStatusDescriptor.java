package com.quickstart.template.contexts.integration.application;

public class IntegrationStatusDescriptor {
    private final String capability;
    private final String providerName;
    private final String mode;
    private final boolean configured;
    private final boolean healthy;
    private final String guidance;

    public IntegrationStatusDescriptor(
            String capability,
            String providerName,
            String mode,
            boolean configured,
            boolean healthy,
            String guidance
    ) {
        this.capability = capability;
        this.providerName = providerName;
        this.mode = mode;
        this.configured = configured;
        this.healthy = healthy;
        this.guidance = guidance;
    }

    public String getCapability() {
        return capability;
    }

    public String getProviderName() {
        return providerName;
    }

    public String getMode() {
        return mode;
    }

    public boolean isConfigured() {
        return configured;
    }

    public boolean isHealthy() {
        return healthy;
    }

    public String getGuidance() {
        return guidance;
    }
}
