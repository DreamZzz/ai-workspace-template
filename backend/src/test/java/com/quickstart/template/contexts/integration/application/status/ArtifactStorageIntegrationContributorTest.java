package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageProvider;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRegistry;
import com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArtifactStorageIntegrationContributorTest {

    @Test
    @DisplayName("artifact contributor should expose local fallback when OSS is selected without credentials")
    void describe_ShouldReportFallbackState() {
        ArtifactStorageRegistry registry = mock(ArtifactStorageRegistry.class);
        ArtifactStorageProvider activeProvider = mock(ArtifactStorageProvider.class);
        when(registry.getActiveProvider()).thenReturn(activeProvider);
        when(activeProvider.getProviderName()).thenReturn("local");

        ArtifactStorageIntegrationContributor contributor = new ArtifactStorageIntegrationContributor(
                registry,
                "oss",
                ""
        );

        IntegrationStatusDescriptor descriptor = contributor.describe();

        assertThat(descriptor.getCapability()).isEqualTo("artifact-storage");
        assertThat(descriptor.getProviderName()).isEqualTo("local");
        assertThat(descriptor.isConfigured()).isFalse();
        assertThat(descriptor.isHealthy()).isTrue();
        assertThat(descriptor.getGuidance()).contains("已回退到 local");
    }

    @Test
    @DisplayName("artifact contributor should report OSS mode when remote storage is active and configured")
    void describe_ShouldReportConfiguredOssMode() {
        ArtifactStorageRegistry registry = mock(ArtifactStorageRegistry.class);
        ArtifactStorageProvider activeProvider = mock(ArtifactStorageProvider.class);
        when(registry.getActiveProvider()).thenReturn(activeProvider);
        when(activeProvider.getProviderName()).thenReturn("oss");

        ArtifactStorageIntegrationContributor contributor = new ArtifactStorageIntegrationContributor(
                registry,
                "oss",
                "access-key"
        );

        IntegrationStatusDescriptor descriptor = contributor.describe();

        assertThat(descriptor.getProviderName()).isEqualTo("oss");
        assertThat(descriptor.isConfigured()).isTrue();
        assertThat(descriptor.getGuidance()).contains("OSS artifact");
    }
}
