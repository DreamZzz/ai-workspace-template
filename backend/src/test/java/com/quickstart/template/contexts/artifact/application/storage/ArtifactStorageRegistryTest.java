package com.quickstart.template.contexts.artifact.application.storage;

import com.quickstart.template.contexts.artifact.domain.Artifact;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ArtifactStorageRegistryTest {

    @Test
    @DisplayName("registry should resolve selected provider when available")
    void shouldResolveSelectedProviderWhenAvailable() {
        ArtifactStorageProvider localProvider = new StubArtifactStorageProvider("local");
        ArtifactStorageProvider ossProvider = new StubArtifactStorageProvider("oss");

        ArtifactStorageRegistry registry = new ArtifactStorageRegistry(List.of(localProvider, ossProvider), "oss");

        assertSame(ossProvider, registry.getActiveProvider());
    }

    @Test
    @DisplayName("registry should fall back to local provider when selected provider is unavailable")
    void shouldFallbackToLocalProviderWhenSelectedProviderUnavailable() {
        ArtifactStorageProvider localProvider = new StubArtifactStorageProvider("local");
        ArtifactStorageRegistry registry = new ArtifactStorageRegistry(List.of(localProvider), "oss");

        assertSame(localProvider, registry.getActiveProvider());
        assertEquals("oss", registry.getSelectedProviderName());
    }

    @Test
    @DisplayName("registry should resolve provider from persisted artifact storageProvider")
    void shouldResolveProviderFromArtifactStorageProvider() {
        ArtifactStorageProvider localProvider = new StubArtifactStorageProvider("local");
        ArtifactStorageProvider ossProvider = new StubArtifactStorageProvider("oss");
        ArtifactStorageRegistry registry = new ArtifactStorageRegistry(List.of(localProvider, ossProvider), "local");

        Artifact artifact = new Artifact();
        artifact.setStorageProvider("oss");

        assertSame(ossProvider, registry.getProviderForArtifact(artifact));
    }

    private record StubArtifactStorageProvider(String providerName) implements ArtifactStorageProvider {
        @Override
        public String getProviderName() {
            return providerName;
        }

        @Override
        public StoredArtifactPayload storeGeneratedArtifact(ArtifactStorageRequest request) {
            return new StoredArtifactPayload(providerName, "INLINE", null, null, request.content());
        }

        @Override
        public String readArtifactContent(Artifact artifact) {
            return artifact.getContent();
        }
    }
}
