package com.quickstart.template.contexts.artifact.infrastructure.storage;

import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageProvider;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRequest;
import com.quickstart.template.contexts.artifact.application.storage.StoredArtifactPayload;
import com.quickstart.template.contexts.artifact.domain.Artifact;
import org.springframework.stereotype.Component;

@Component
public class LocalArtifactStorageProvider implements ArtifactStorageProvider {
    @Override
    public String getProviderName() {
        return "local";
    }

    @Override
    public StoredArtifactPayload storeGeneratedArtifact(ArtifactStorageRequest request) {
        return new StoredArtifactPayload(
                getProviderName(),
                "INLINE",
                null,
                null,
                request.content()
        );
    }

    @Override
    public String readArtifactContent(Artifact artifact) {
        return artifact.getContent();
    }
}
