package com.quickstart.template.contexts.artifact.application.storage;

public record StoredArtifactPayload(
        String storageProvider,
        String contentMode,
        String storageKey,
        String url,
        String persistedContent
) {
}
