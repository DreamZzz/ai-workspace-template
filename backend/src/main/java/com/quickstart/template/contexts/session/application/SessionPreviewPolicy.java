package com.quickstart.template.contexts.session.application;

import org.springframework.stereotype.Component;

@Component
public class SessionPreviewPolicy {
    private static final int MAX_PREVIEW_LENGTH = 120;

    public String toPreview(String content) {
        if (content == null) {
            return null;
        }
        String normalized = content.trim().replaceAll("\\s+", " ");
        if (normalized.isBlank()) {
            return null;
        }
        return normalized.length() > MAX_PREVIEW_LENGTH
                ? normalized.substring(0, MAX_PREVIEW_LENGTH)
                : normalized;
    }
}
