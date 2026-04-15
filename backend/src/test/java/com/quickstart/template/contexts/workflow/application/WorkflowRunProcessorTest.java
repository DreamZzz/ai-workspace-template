package com.quickstart.template.contexts.workflow.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.workflow.application.task.WorkflowTaskDispatcher;
import com.quickstart.template.contexts.workflow.application.task.WorkflowTaskRegistry;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionContext;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionResult;
import com.quickstart.template.contexts.workflow.application.template.WorkflowExecutionTemplate;
import com.quickstart.template.contexts.workflow.application.template.WorkflowTemplateRegistry;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowTaskRepository;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowRunRepository;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkflowRunProcessorTest {

    @Test
    @DisplayName("executeRun should complete the run, emit events, create artifact, and append assistant entry")
    void executeRun_ShouldCompleteRunAndPersistOutputs() {
        WorkflowRunRepository workflowRunRepository = mock(WorkflowRunRepository.class);
        WorkflowEventLogService workflowEventLogService = mock(WorkflowEventLogService.class);
        ArtifactService artifactService = mock(ArtifactService.class);
        SessionService sessionService = mock(SessionService.class);
        WorkflowTaskRepository workflowTaskRepository = mock(WorkflowTaskRepository.class);
        WorkflowTaskRegistry workflowTaskRegistry = mock(WorkflowTaskRegistry.class);
        WorkflowTaskDispatcher workflowTaskDispatcher = mock(WorkflowTaskDispatcher.class);
        WorkflowExecutionTemplate assistantTemplate = mock(WorkflowExecutionTemplate.class);
        when(assistantTemplate.getWorkflowType()).thenReturn("assistant-chat");
        WorkflowTemplateRegistry workflowTemplateRegistry = new WorkflowTemplateRegistry(List.of(assistantTemplate));
        WorkflowPayloadCodec workflowPayloadCodec = new WorkflowPayloadCodec(new ObjectMapper());

        WorkflowRun run = buildRun(22L, "assistant-chat");
        WorkflowExecutionResult result = new WorkflowExecutionResult(
                "Assistant response: hello",
                "Assistant response: hello",
                "assistant-chat-result",
                "TEXT_RESPONSE",
                "Assistant response: hello",
                Map.of("tokensEstimated", 6)
        );

        when(assistantTemplate.execute(any(WorkflowExecutionContext.class))).thenReturn(result);
        when(workflowRunRepository.findById(22L)).thenReturn(Optional.of(run));
        when(workflowRunRepository.save(any(WorkflowRun.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WorkflowRunProcessor processor = new WorkflowRunProcessor(
                workflowRunRepository,
                workflowEventLogService,
                workflowPayloadCodec,
                workflowTemplateRegistry,
                artifactService,
                sessionService,
                workflowTaskRepository,
                workflowTaskRegistry,
                workflowTaskDispatcher
        );

        processor.executeRun(22L);

        assertEquals("COMPLETED", run.getStatus());
        assertEquals("Assistant response: hello", run.getSummary());
        assertNotNull(run.getCompletedAt());
        verify(artifactService).createGeneratedArtifact(
                run,
                "assistant-chat-result",
                "TEXT_RESPONSE",
                "Assistant response: hello"
        );

        ArgumentCaptor<String> metadataCaptor = ArgumentCaptor.forClass(String.class);
        verify(sessionService).appendAssistantEntry(eq(run.getSession()), eq("Assistant response: hello"), metadataCaptor.capture());
        assertTrue(metadataCaptor.getValue().contains("\"runId\":22"));

        verify(workflowEventLogService).appendEvent(
                eq(run),
                eq("progress"),
                eq("dispatch"),
                eq("RUNNING"),
                eq("Workflow dispatch started"),
                argThat(delta -> delta != null
                        && "hello from processor".equals(delta.get("text"))
                        && "hello from processor".equals(delta.get("message"))),
                isNull(),
                eq(run.getRequestId()),
                eq("dispatch"),
                eq("RUNNING")
        );
        verify(workflowEventLogService).appendEvent(
                eq(run),
                eq("delta"),
                eq("run"),
                eq("RUNNING"),
                eq("Workflow produced output"),
                isNull(),
                eq(Map.of("summary", "Assistant response: hello")),
                eq(run.getRequestId()),
                eq("processing"),
                eq("PROCESSING")
        );
        verify(workflowEventLogService).appendEvent(
                eq(run),
                eq("output"),
                eq("run"),
                eq("COMPLETED"),
                eq("Workflow completed"),
                isNull(),
                eq(Map.of("tokensEstimated", 6)),
                eq(run.getRequestId()),
                eq("completed"),
                eq("COMPLETED")
        );
    }

    @Test
    @DisplayName("executeRun should fail the run and emit an error event when template execution throws")
    void executeRun_ShouldFailRunWhenTemplateThrows() {
        WorkflowRunRepository workflowRunRepository = mock(WorkflowRunRepository.class);
        WorkflowEventLogService workflowEventLogService = mock(WorkflowEventLogService.class);
        ArtifactService artifactService = mock(ArtifactService.class);
        SessionService sessionService = mock(SessionService.class);
        WorkflowTaskRepository workflowTaskRepository = mock(WorkflowTaskRepository.class);
        WorkflowTaskRegistry workflowTaskRegistry = mock(WorkflowTaskRegistry.class);
        WorkflowTaskDispatcher workflowTaskDispatcher = mock(WorkflowTaskDispatcher.class);
        WorkflowExecutionTemplate assistantTemplate = mock(WorkflowExecutionTemplate.class);
        when(assistantTemplate.getWorkflowType()).thenReturn("assistant-chat");
        WorkflowTemplateRegistry workflowTemplateRegistry = new WorkflowTemplateRegistry(List.of(assistantTemplate));
        WorkflowPayloadCodec workflowPayloadCodec = new WorkflowPayloadCodec(new ObjectMapper());

        WorkflowRun run = buildRun(33L, "assistant-chat");

        when(assistantTemplate.execute(any(WorkflowExecutionContext.class))).thenThrow(new IllegalStateException("template boom"));
        when(workflowRunRepository.findById(33L)).thenReturn(Optional.of(run));
        when(workflowRunRepository.save(any(WorkflowRun.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WorkflowRunProcessor processor = new WorkflowRunProcessor(
                workflowRunRepository,
                workflowEventLogService,
                workflowPayloadCodec,
                workflowTemplateRegistry,
                artifactService,
                sessionService,
                workflowTaskRepository,
                workflowTaskRegistry,
                workflowTaskDispatcher
        );

        processor.executeRun(33L);

        assertEquals("FAILED", run.getStatus());
        assertEquals("template boom", run.getErrorMessage());
        assertNotNull(run.getCompletedAt());
        verify(artifactService, never()).createGeneratedArtifact(any(), any(), any(), any());
        verify(sessionService, never()).appendAssistantEntry(any(), any(), any());
        verify(workflowEventLogService).appendEvent(
                eq(run),
                eq("error"),
                eq("run"),
                eq("FAILED"),
                eq("template boom"),
                isNull(),
                isNull(),
                eq(run.getRequestId()),
                eq("failed"),
                eq("FAILED")
        );
    }

    private WorkflowRun buildRun(Long runId, String workflowType) {
        User owner = new User();
        owner.setId(7L);
        owner.setUsername("workflow-user");
        owner.setEmail("workflow@example.com");
        owner.setPassword("encoded-password");

        Workspace workspace = new Workspace();
        workspace.setId(11L);
        workspace.setSlug("personal-workspace");
        workspace.setName("Personal Workspace");
        workspace.setOwner(owner);

        WorkspaceSession session = new WorkspaceSession();
        session.setId(13L);
        session.setWorkspace(workspace);
        session.setOwner(owner);
        session.setTitle("Workflow Session");
        session.setStatus("ACTIVE");
        session.setLastActivityAt(LocalDateTime.now());

        WorkflowRun run = new WorkflowRun();
        run.setId(runId);
        run.setOwner(owner);
        run.setWorkspace(workspace);
        run.setSession(session);
        run.setWorkflowType(workflowType);
        run.setStatus("RUNNING");
        run.setExecutionMode("INLINE");
        run.setTaskState("RUNNING");
        run.setCurrentPhase("dispatch");
        run.setRequestId("run-test-" + runId);
        run.setInputJson("{\"message\":\"hello from processor\"}");
        run.setStartedAt(LocalDateTime.now());
        return run;
    }
}
