package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class IntegrationStatusRegistryTest {

    @Test
    @DisplayName("registry should return capability descriptors in stable order")
    void listStatuses_ShouldSortContributorsByOrder() {
        IntegrationStatusRegistry registry = new IntegrationStatusRegistry(List.of(
                contributor(30, "artifact-storage"),
                contributor(10, "auth-sms"),
                contributor(20, "auth-mail")
        ));

        List<IntegrationStatusDescriptor> statuses = registry.listStatuses();

        assertThat(statuses).extracting(IntegrationStatusDescriptor::getCapability)
                .containsExactly("auth-sms", "auth-mail", "artifact-storage");
    }

    private IntegrationCapabilityContributor contributor(int order, String capability) {
        return new IntegrationCapabilityContributor() {
            @Override
            public int getOrder() {
                return order;
            }

            @Override
            public IntegrationStatusDescriptor describe() {
                return new IntegrationStatusDescriptor(capability, capability, capability, true, true, capability);
            }
        };
    }
}
