package com.quickstart.template.contexts.workflow.application.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.workflow.application.WorkflowEventLogService;
import com.quickstart.template.contexts.workflow.application.WorkflowPayloadCodec;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workflow.domain.WorkflowTask;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowRunRepository;
import com.quickstart.template.contexts.workflow.infrastructure.persistence.WorkflowTaskRepository;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WorkflowTaskProcessorTest {

    @Test
    @DisplayName("process should drive async artifact task from queued to completed and create artifact")
    void process_ShouldCompleteMockAsyncArtifactTask() {
        WorkflowTaskRepository workflowTaskRepository = mock(WorkflowTaskRepository.class);
        WorkflowRunRepository workflowRunRepository = mock(WorkflowRunRepository.class);
        WorkflowEventLogService workflowEventLogService = mock(WorkflowEventLogService.class);
        ArtifactService artifactService = mock(ArtifactService.class);
        SessionService sessionService = mock(SessionService.class);

        WorkflowTask task = buildTask();
        WorkflowRun run = buildRun();

        when(workflowTaskRepository.findById(91L)).thenReturn(Optional.of(task));
        when(workflowRunRepository.findById(22L)).thenReturn(Optional.of(run));
        when(workflowTaskRepository.save(any(WorkflowTask.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(workflowRunRepository.save(any(WorkflowRun.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WorkflowTaskProcessor processor = new WorkflowTaskProcessor(
                workflowTaskRepository,
                workflowRunRepository,
                new WorkflowTaskRegistry(java.util.List.of(new MockAsyncArtifactTaskAdapter())),
                new WorkflowPayloadCodec(new ObjectMapper()),
                workflowEventLogService,
                artifactService,
                sessionService
        );

        boolean first = processor.process(91L);
        boolean second = processor.process(91L);
        boolean third = processor.process(91L);
        boolean fourth = processor.process(91L);

        assertFalse(first);
        assertFalse(second);
        assertTrue(third);
        assertTrue(fourth);
        assertEquals("COMPLETED", run.getStatus());
        assertEquals("COMPLETED", run.getTaskState());
        assertEquals("completed", run.getCurrentPhase());
        assertTrue(run.getSummary().contains("Async artifact generated from"));
        verify(artifactService).createGeneratedArtifact(run, "async-artifact-generation-result", "ASYNC_TEXT_ARTIFACT", run.getSummary());
        verify(sessionService).appendAssistantEntry(any(), any(), any());
    }

    private WorkflowRun buildRun() {
        User owner = new User();
        owner.setId(7L);
        owner.setUsername("workflow-user");

        Workspace workspace = new Workspace();
        workspace.setId(11L);
        workspace.setName("Personal Workspace");

        WorkspaceSession session = new WorkspaceSession();
        session.setId(13L);
        session.setWorkspace(workspace);
        session.setOwner(owner);
        session.setTitle("Workflow Session");
        session.setStatus("ACTIVE");
        session.setLastActivityAt(LocalDateTime.now());

        WorkflowRun run = new WorkflowRun();
        run.setId(22L);
        run.setOwner(owner);
        run.setWorkspace(workspace);
        run.setSession(session);
        run.setWorkflowType("async-artifact-generation");
        run.setStatus("RUNNING");
        run.setExecutionMode("ASYNC_TASK");
        run.setTaskState("QUEUED");
        run.setCurrentPhase("queued");
        run.setRequestId("run-request-22");
        run.setInputJson("{\"text\":\"生成一个异步产物说明\"}");
        run.setStartedAt(LocalDateTime.now());
        return run;
    }

    private WorkflowTask buildTask() {
        WorkflowTask task = new WorkflowTask();
        ReflectionTestUtils.setField(task, "id", 91L);
        task.setTaskType("async-artifact-generation");
        task.setProviderName("mock-async");
        task.setTaskState("QUEUED");
        task.setPhase("queued");
        task.setAttemptCount(0);
        task.setRequestId("run-request-22");
        task.setLastPolledAt(LocalDateTime.now());
        task.setExternalTaskId("mock-task-seeded");
        WorkflowRun run = new WorkflowRun();
        run.setId(22L);
        task.setRun(run);
        return task;
    }
}
