package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.session.api.dto.CreateSessionRequest;
import org.springframework.stereotype.Component;

@Component
public class SessionTitlePolicy {
    private static final int MAX_GENERATED_TITLE_LENGTH = 60;

    private final SessionPreviewPolicy sessionPreviewPolicy;

    public SessionTitlePolicy(SessionPreviewPolicy sessionPreviewPolicy) {
        this.sessionPreviewPolicy = sessionPreviewPolicy;
    }

    public String resolveTitle(CreateSessionRequest request) {
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            return request.getTitle().trim();
        }
        if (request.getInitialMessage() != null && !request.getInitialMessage().isBlank()) {
            String preview = sessionPreviewPolicy.toPreview(request.getInitialMessage());
            if (preview == null) {
                return "New Session";
            }
            return preview.length() > MAX_GENERATED_TITLE_LENGTH
                    ? preview.substring(0, MAX_GENERATED_TITLE_LENGTH)
                    : preview;
        }
        return "New Session";
    }
}
