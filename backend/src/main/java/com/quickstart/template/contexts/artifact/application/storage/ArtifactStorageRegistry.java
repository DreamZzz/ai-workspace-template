package com.quickstart.template.contexts.artifact.application.storage;

import com.quickstart.template.contexts.artifact.domain.Artifact;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class ArtifactStorageRegistry {
    private final Map<String, ArtifactStorageProvider> providersByName;
    private final ArtifactStorageProvider defaultProvider;
    private final String selectedProviderName;

    public ArtifactStorageRegistry(
            List<ArtifactStorageProvider> providers,
            @Value("${app.artifact.storage.provider:local}") String selectedProviderName
    ) {
        this.providersByName = new LinkedHashMap<>();
        for (ArtifactStorageProvider provider : providers) {
            providersByName.put(normalize(provider.getProviderName()), provider);
        }
        this.defaultProvider = providersByName.get("local");
        this.selectedProviderName = normalize(selectedProviderName);
    }

    public ArtifactStorageProvider getActiveProvider() {
        ArtifactStorageProvider selectedProvider = providersByName.get(selectedProviderName);
        if (selectedProvider != null) {
            return selectedProvider;
        }
        return defaultProvider != null ? defaultProvider : providersByName.values().stream().findFirst().orElseThrow();
    }

    public ArtifactStorageProvider getProviderForArtifact(Artifact artifact) {
        if (artifact == null || artifact.getStorageProvider() == null || artifact.getStorageProvider().isBlank()) {
            return getActiveProvider();
        }
        ArtifactStorageProvider storedProvider = providersByName.get(normalize(artifact.getStorageProvider()));
        return storedProvider != null ? storedProvider : getActiveProvider();
    }

    public String getSelectedProviderName() {
        return selectedProviderName;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "local";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
