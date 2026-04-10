package com.quickstart.template.platform.admin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;

@Service
public class AdminAccessService {
    private final String adminSecret;
    private final boolean debugBypassEnabled;
    private final Environment environment;

    public AdminAccessService(
            @Value("${app.admin.secret:}") String adminSecret,
            @Value("${app.admin.debug-bypass-enabled:false}") boolean debugBypassEnabled,
            Environment environment
    ) {
        this.adminSecret = adminSecret;
        this.debugBypassEnabled = debugBypassEnabled;
        this.environment = environment;
    }

    public boolean hasAccess(String providedSecret) {
        if (adminSecret != null && !adminSecret.isBlank()) {
            return adminSecret.equals(providedSecret);
        }
        return debugBypassEnabled && environment.acceptsProfiles(Profiles.of("local", "dev"));
    }
}
