package com.quickstart.template.contexts.artifact.application.storage;

import com.quickstart.template.contexts.workflow.domain.WorkflowRun;

public record ArtifactStorageRequest(
        WorkflowRun run,
        String artifactName,
        String artifactType,
        String content
) {
}
