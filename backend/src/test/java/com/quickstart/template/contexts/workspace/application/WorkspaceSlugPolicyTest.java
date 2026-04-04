package com.quickstart.template.contexts.workspace.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WorkspaceSlugPolicyTest {
    private final WorkspaceSlugPolicy policy = new WorkspaceSlugPolicy();

    @Test
    @DisplayName("buildPersonalSlug should normalize username into stable workspace slug")
    void buildPersonalSlug_ShouldNormalizeUsername() {
        assertThat(policy.buildPersonalSlug(" Zhao Qiang "))
                .isEqualTo("zhao-qiang-workspace");
    }

    @Test
    @DisplayName("buildPersonalSlug should fall back when username is blank")
    void buildPersonalSlug_ShouldFallbackForBlankValue() {
        assertThat(policy.buildPersonalSlug("   "))
                .isEqualTo("workspace-workspace");
    }
}
