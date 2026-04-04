package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.session.domain.SessionEntry;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.session.infrastructure.persistence.SessionEntryRepository;
import com.quickstart.template.contexts.session.infrastructure.persistence.WorkspaceSessionRepository;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SessionEntryAppenderTest {

    @Test
    @DisplayName("appendAssistantEntry should persist entry and refresh session activity state")
    void appendAssistantEntry_ShouldPersistEntryAndTouchSession() {
        SessionEntryRepository sessionEntryRepository = mock(SessionEntryRepository.class);
        WorkspaceSessionRepository sessionRepository = mock(WorkspaceSessionRepository.class);
        when(sessionRepository.save(org.mockito.ArgumentMatchers.any(WorkspaceSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SessionEntryAppender appender = new SessionEntryAppender(
                sessionEntryRepository,
                sessionRepository,
                new SessionPreviewPolicy()
        );

        WorkspaceSession session = buildSession();
        appender.appendAssistantEntry(session, " Assistant   response ", "{\"runId\":22}");

        ArgumentCaptor<SessionEntry> entryCaptor = ArgumentCaptor.forClass(SessionEntry.class);
        verify(sessionEntryRepository).save(entryCaptor.capture());
        assertThat(entryCaptor.getValue().getRole()).isEqualTo("assistant");
        assertThat(entryCaptor.getValue().getContent()).isEqualTo(" Assistant   response ");

        ArgumentCaptor<WorkspaceSession> sessionCaptor = ArgumentCaptor.forClass(WorkspaceSession.class);
        verify(sessionRepository).save(sessionCaptor.capture());
        assertThat(sessionCaptor.getValue().getLastEntryPreview()).isEqualTo("Assistant response");
        assertThat(sessionCaptor.getValue().getLastActivityAt()).isNotNull();
    }

    private WorkspaceSession buildSession() {
        User owner = new User();
        owner.setId(1L);
        owner.setUsername("demo");
        owner.setPassword("encoded");
        owner.setEmail("demo@example.com");

        Workspace workspace = new Workspace();
        workspace.setId(2L);
        workspace.setOwner(owner);
        workspace.setSlug("demo-workspace");
        workspace.setName("Demo Workspace");

        WorkspaceSession session = new WorkspaceSession();
        session.setId(3L);
        session.setOwner(owner);
        session.setWorkspace(workspace);
        session.setTitle("Demo Session");
        session.setStatus("ACTIVE");
        return session;
    }
}
