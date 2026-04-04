package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor;

abstract class AbstractIntegrationCapabilityContributor implements IntegrationCapabilityContributor {
    protected IntegrationStatusDescriptor descriptor(
            String capability,
            String providerName,
            String mode,
            boolean configured,
            boolean healthy,
            String guidance
    ) {
        return new IntegrationStatusDescriptor(capability, providerName, mode, configured, healthy, guidance);
    }

    protected boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    protected boolean isLogLike(String value) {
        return "log".equalsIgnoreCase(value) || "mock".equalsIgnoreCase(value);
    }

    protected boolean isLocalLike(String value) {
        return "local".equalsIgnoreCase(value) || "minio".equalsIgnoreCase(value);
    }
}
