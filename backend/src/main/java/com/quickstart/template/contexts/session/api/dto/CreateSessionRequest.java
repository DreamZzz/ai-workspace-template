package com.quickstart.template.contexts.session.api.dto;

import jakarta.validation.constraints.Size;

public class CreateSessionRequest {
    @Size(max = 160)
    private String title;

    @Size(max = 4000)
    private String initialMessage;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInitialMessage() {
        return initialMessage;
    }

    public void setInitialMessage(String initialMessage) {
        this.initialMessage = initialMessage;
    }
}
