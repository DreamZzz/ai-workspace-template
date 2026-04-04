package com.quickstart.template.contexts.session.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SessionPreviewPolicyTest {
    private final SessionPreviewPolicy policy = new SessionPreviewPolicy();

    @Test
    @DisplayName("toPreview should normalize whitespace and truncate long content")
    void toPreview_ShouldNormalizeAndTruncate() {
        String preview = policy.toPreview("  hello   world  " + "x".repeat(140));

        assertThat(preview).startsWith("hello world");
        assertThat(preview).hasSize(120);
        assertThat(preview).doesNotContain("  ");
    }

    @Test
    @DisplayName("toPreview should return null for blank content")
    void toPreview_ShouldReturnNullForBlankContent() {
        assertThat(policy.toPreview("   \n  ")).isNull();
    }
}
