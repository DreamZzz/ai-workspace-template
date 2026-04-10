package com.quickstart.template.contexts.integration.application.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsIntegrationContributorTest {

    @Test
    @DisplayName("log analytics should be configured and healthy")
    void describe_ShouldSupportLogMode() {
        AnalyticsIntegrationContributor contributor = new AnalyticsIntegrationContributor("log", "");

        var descriptor = contributor.describe();

        assertThat(descriptor.getCapability()).isEqualTo("analytics");
        assertThat(descriptor.getMode()).isEqualTo("mock");
        assertThat(descriptor.isConfigured()).isTrue();
        assertThat(descriptor.isHealthy()).isTrue();
    }

    @Test
    @DisplayName("http analytics without endpoint should show unconfigured")
    void describe_ShouldRequireEndpointForHttp() {
        AnalyticsIntegrationContributor contributor = new AnalyticsIntegrationContributor("http", "");

        var descriptor = contributor.describe();

        assertThat(descriptor.getProviderName()).isEqualTo("http");
        assertThat(descriptor.isConfigured()).isFalse();
        assertThat(descriptor.isHealthy()).isFalse();
    }
}
