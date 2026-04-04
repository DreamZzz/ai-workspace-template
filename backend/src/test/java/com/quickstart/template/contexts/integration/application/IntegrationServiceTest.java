package com.quickstart.template.contexts.integration.application;

import com.quickstart.template.contexts.integration.api.dto.IntegrationStatusDTO;
import com.quickstart.template.contexts.integration.application.status.IntegrationStatusRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IntegrationServiceTest {

    @Test
    @DisplayName("listStatuses should map registry descriptors to API DTOs")
    void listStatuses_ShouldMapDescriptors() {
        IntegrationStatusRegistry registry = mock(IntegrationStatusRegistry.class);
        when(registry.listStatuses()).thenReturn(List.of(
                new IntegrationStatusDescriptor("workflow-runtime", "in-process", "in-process", true, true, "ok")
        ));

        IntegrationService service = new IntegrationService(registry);

        List<IntegrationStatusDTO> statuses = service.listStatuses();

        assertThat(statuses).hasSize(1);
        assertThat(statuses.get(0).getCapability()).isEqualTo("workflow-runtime");
        assertThat(statuses.get(0).getProviderName()).isEqualTo("in-process");
        assertThat(statuses.get(0).getConfigured()).isTrue();
        assertThat(statuses.get(0).getHealthy()).isTrue();
    }
}
