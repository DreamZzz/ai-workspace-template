package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor;

public interface IntegrationCapabilityContributor {
    int getOrder();

    IntegrationStatusDescriptor describe();
}
