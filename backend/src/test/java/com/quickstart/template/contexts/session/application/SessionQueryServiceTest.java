package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.session.api.dto.SessionDTO;
import com.quickstart.template.contexts.session.domain.SessionEntry;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.session.infrastructure.persistence.SessionEntryRepository;
import com.quickstart.template.contexts.session.infrastructure.persistence.WorkspaceSessionRepository;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SessionQueryServiceTest {

    @Test
    @DisplayName("getSessionDetail should map ordered entries into session detail DTO")
    void getSessionDetail_ShouldMapEntries() {
        WorkspaceSessionRepository sessionRepository = mock(WorkspaceSessionRepository.class);
        SessionEntryRepository sessionEntryRepository = mock(SessionEntryRepository.class);
        SessionMapper mapper = new SessionMapper();
        SessionQueryService service = new SessionQueryService(sessionRepository, sessionEntryRepository, mapper);

        WorkspaceSession session = buildSession();
        SessionEntry userEntry = buildEntry(10L, session, "user", "hello", null);
        SessionEntry assistantEntry = buildEntry(11L, session, "assistant", "world", "{\"runId\":1}");

        when(sessionRepository.findByIdAndOwnerId(3L, 1L)).thenReturn(Optional.of(session));
        when(sessionEntryRepository.countBySessionId(3L)).thenReturn(2L);
        when(sessionEntryRepository.findAllBySessionIdOrderByCreatedAtAsc(3L)).thenReturn(List.of(userEntry, assistantEntry));

        Optional<SessionDTO> result = service.getSessionDetail(3L, 1L);

        assertThat(result).isPresent();
        assertThat(result.get().getMessageCount()).isEqualTo(2);
        assertThat(result.get().getMessages()).hasSize(2);
        assertThat(result.get().getMessages().get(1).getRole()).isEqualTo("assistant");
        assertThat(result.get().getMessages().get(1).getEventType()).isEqualTo("{\"runId\":1}");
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
        session.setLastEntryPreview("world");
        session.setLastActivityAt(LocalDateTime.now());
        return session;
    }

    private SessionEntry buildEntry(Long id, WorkspaceSession session, String role, String content, String metadataJson) {
        SessionEntry entry = new SessionEntry();
        entry.setId(id);
        entry.setSession(session);
        entry.setRole(role);
        entry.setContent(content);
        entry.setMetadataJson(metadataJson);
        return entry;
    }
}
