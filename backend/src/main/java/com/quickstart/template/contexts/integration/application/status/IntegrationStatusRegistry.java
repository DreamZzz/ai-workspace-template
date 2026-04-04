package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class IntegrationStatusRegistry {
    private final List<IntegrationCapabilityContributor> contributors;

    public IntegrationStatusRegistry(List<IntegrationCapabilityContributor> contributors) {
        this.contributors = contributors.stream()
                .sorted(Comparator.comparingInt(IntegrationCapabilityContributor::getOrder)
                        .thenComparing(contributor -> contributor.describe().getCapability()))
                .toList();
    }

    public List<IntegrationStatusDescriptor> listStatuses() {
        return contributors.stream()
                .map(IntegrationCapabilityContributor::describe)
                .toList();
    }
}
