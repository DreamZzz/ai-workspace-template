package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.session.api.dto.CreateSessionRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SessionTitlePolicyTest {
    private final SessionTitlePolicy policy = new SessionTitlePolicy(new SessionPreviewPolicy());

    @Test
    @DisplayName("resolveTitle should prefer explicit title")
    void resolveTitle_ShouldPreferExplicitTitle() {
        CreateSessionRequest request = new CreateSessionRequest();
        request.setTitle("  Product QA  ");
        request.setInitialMessage("ignored");

        assertThat(policy.resolveTitle(request)).isEqualTo("Product QA");
    }

    @Test
    @DisplayName("resolveTitle should derive title from initial message preview")
    void resolveTitle_ShouldDeriveFromInitialMessage() {
        CreateSessionRequest request = new CreateSessionRequest();
        request.setInitialMessage("  This is a long first prompt that should become the derived session title after normalization.  ");

        assertThat(policy.resolveTitle(request))
                .startsWith("This is a long first prompt")
                .hasSizeLessThanOrEqualTo(60);
    }

    @Test
    @DisplayName("resolveTitle should fall back to New Session when request is empty")
    void resolveTitle_ShouldReturnDefaultTitle() {
        CreateSessionRequest request = new CreateSessionRequest();

        assertThat(policy.resolveTitle(request)).isEqualTo("New Session");
    }
}
