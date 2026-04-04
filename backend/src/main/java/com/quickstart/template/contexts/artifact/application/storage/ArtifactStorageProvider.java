package com.quickstart.template.contexts.artifact.application.storage;

import com.quickstart.template.contexts.artifact.domain.Artifact;

public interface ArtifactStorageProvider {
    String getProviderName();

    StoredArtifactPayload storeGeneratedArtifact(ArtifactStorageRequest request);

    String readArtifactContent(Artifact artifact);
}
