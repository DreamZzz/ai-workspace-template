package com.quickstart.template.contexts.workspace.application;

import com.quickstart.template.contexts.account.domain.User;
import org.springframework.stereotype.Component;

@Component
public class WorkspaceNamingPolicy {
    public String buildPersonalName(User user) {
        String baseName = (user.getDisplayName() == null || user.getDisplayName().isBlank())
                ? user.getUsername()
                : user.getDisplayName();
        return baseName + " Workspace";
    }

    public String buildPersonalDescription() {
        return "Default personal workspace";
    }
}
