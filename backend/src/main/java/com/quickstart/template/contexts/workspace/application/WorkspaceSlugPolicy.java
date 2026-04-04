package com.quickstart.template.contexts.workspace.application;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class WorkspaceSlugPolicy {
    public String buildPersonalSlug(String username) {
        String normalized = username == null ? "workspace" : username.trim().toLowerCase(Locale.ROOT);
        normalized = normalized.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (normalized.isBlank()) {
            normalized = "workspace";
        }
        return normalized + "-workspace";
    }
}
