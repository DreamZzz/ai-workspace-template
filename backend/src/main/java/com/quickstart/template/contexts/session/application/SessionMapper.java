package com.quickstart.template.contexts.session.application;

import com.quickstart.template.contexts.session.api.dto.SessionDTO;
import com.quickstart.template.contexts.session.api.dto.SessionMessageDTO;
import com.quickstart.template.contexts.session.domain.SessionEntry;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SessionMapper {
    public SessionDTO toDto(WorkspaceSession session, long messageCount) {
        return new SessionDTO(
                session.getId(),
                session.getWorkspace().getId(),
                session.getTitle(),
                session.getStatus(),
                session.getLastEntryPreview(),
                messageCount,
                session.getLastActivityAt(),
                session.getCreatedAt(),
                session.getUpdatedAt()
        );
    }

    public SessionDTO toDetailDto(WorkspaceSession session, long messageCount, List<SessionEntry> entries) {
        SessionDTO dto = toDto(session, messageCount);
        dto.setMessages(entries.stream().map(this::toMessageDto).toList());
        return dto;
    }

    public SessionMessageDTO toMessageDto(SessionEntry entry) {
        SessionMessageDTO dto = new SessionMessageDTO();
        dto.setId(entry.getId());
        dto.setSessionId(entry.getSession().getId());
        dto.setRole(entry.getRole());
        dto.setContent(entry.getContent());
        dto.setEventType(entry.getMetadataJson());
        dto.setCreatedAt(entry.getCreatedAt());
        return dto;
    }
}
