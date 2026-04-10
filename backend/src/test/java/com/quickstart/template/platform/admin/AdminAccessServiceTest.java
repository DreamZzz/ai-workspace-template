package com.quickstart.template.platform.admin;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class AdminAccessServiceTest {

    @Test
    @DisplayName("secret match should grant access")
    void hasAccess_ShouldAcceptMatchingSecret() {
        AdminAccessService service = new AdminAccessService("secret-123", false, new MockEnvironment());

        assertThat(service.hasAccess("secret-123")).isTrue();
        assertThat(service.hasAccess("wrong")).isFalse();
    }

    @Test
    @DisplayName("debug bypass should only work on local or dev profiles")
    void hasAccess_ShouldAllowLocalDebugBypass() {
        MockEnvironment localEnvironment = new MockEnvironment();
        localEnvironment.setActiveProfiles("local");

        AdminAccessService localService = new AdminAccessService("", true, localEnvironment);
        assertThat(localService.hasAccess(null)).isTrue();

        MockEnvironment prodEnvironment = new MockEnvironment();
        prodEnvironment.setActiveProfiles("prod");

        AdminAccessService prodService = new AdminAccessService("", true, prodEnvironment);
        assertThat(prodService.hasAccess(null)).isFalse();
    }
}
