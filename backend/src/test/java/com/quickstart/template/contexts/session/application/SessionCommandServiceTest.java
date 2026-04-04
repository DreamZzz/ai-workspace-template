package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.session.api.dto.CreateSessionRequest;
import com.quickstart.template.contexts.session.api.dto.SessionDTO;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.session.infrastructure.persistence.WorkspaceSessionRepository;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SessionCommandServiceTest {

    @Test
    @DisplayName("createSession should create a personal-workspace session and append the initial user entry")
    void createSession_ShouldCreateSessionAndAppendInitialEntry() {
        WorkspaceService workspaceService = mock(WorkspaceService.class);
        WorkspaceSessionRepository sessionRepository = mock(WorkspaceSessionRepository.class);
        SessionEntryAppender sessionEntryAppender = mock(SessionEntryAppender.class);
        SessionQueryService sessionQueryService = mock(SessionQueryService.class);
        SessionTitlePolicy sessionTitlePolicy = new SessionTitlePolicy(new SessionPreviewPolicy());
        SessionMapper sessionMapper = new SessionMapper();

        SessionCommandService service = new SessionCommandService(
                workspaceService,
                sessionRepository,
                sessionEntryAppender,
                sessionTitlePolicy,
                sessionQueryService,
                sessionMapper
        );

        User user = buildUser();
        Workspace workspace = buildWorkspace(user);
        WorkspaceSession savedSession = new WorkspaceSession();
        savedSession.setId(8L);
        savedSession.setOwner(user);
        savedSession.setWorkspace(workspace);
        savedSession.setTitle("Hello session");
        savedSession.setStatus("ACTIVE");

        CreateSessionRequest request = new CreateSessionRequest();
        request.setInitialMessage(" Hello session ");

        when(workspaceService.getOrCreatePersonalWorkspace(user)).thenReturn(workspace);
        when(sessionRepository.save(any(WorkspaceSession.class))).thenReturn(savedSession);
        when(sessionQueryService.countMessages(8L)).thenReturn(1L);

        SessionDTO dto = service.createSession(user, request);

        verify(sessionEntryAppender).appendUserEntry(savedSession, "Hello session", null);
        assertThat(dto.getId()).isEqualTo(8L);
        assertThat(dto.getMessageCount()).isEqualTo(1L);
    }

    private User buildUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("demo");
        user.setPassword("encoded");
        user.setEmail("demo@example.com");
        return user;
    }

    private Workspace buildWorkspace(User user) {
        Workspace workspace = new Workspace();
        workspace.setId(2L);
        workspace.setOwner(user);
        workspace.setSlug("demo-workspace");
        workspace.setName("Demo Workspace");
        return workspace;
    }
}
