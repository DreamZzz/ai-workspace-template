package com.quickstart.template.contexts.integration.application;

import com.quickstart.template.contexts.integration.api.dto.IntegrationStatusDTO;
import com.quickstart.template.contexts.integration.application.status.IntegrationStatusRegistry;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IntegrationService {
    private final IntegrationStatusRegistry integrationStatusRegistry;

    public IntegrationService(IntegrationStatusRegistry integrationStatusRegistry) {
        this.integrationStatusRegistry = integrationStatusRegistry;
    }

    public List<IntegrationStatusDTO> listStatuses() {
        return integrationStatusRegistry.listStatuses().stream()
                .map(this::toDto)
                .toList();
    }

    private IntegrationStatusDTO toDto(IntegrationStatusDescriptor descriptor) {
        IntegrationStatusDTO dto = new IntegrationStatusDTO();
        dto.setCapability(descriptor.getCapability());
        dto.setProviderName(descriptor.getProviderName());
        dto.setMode(descriptor.getMode());
        dto.setConfigured(descriptor.isConfigured());
        dto.setHealthy(descriptor.isHealthy());
        dto.setGuidance(descriptor.getGuidance());
        return dto;
    }
}
