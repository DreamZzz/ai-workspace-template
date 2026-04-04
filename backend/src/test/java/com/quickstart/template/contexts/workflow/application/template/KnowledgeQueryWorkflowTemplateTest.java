package com.quickstart.template.contexts.workflow.application.template;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeMatchDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryResponseDTO;
import com.quickstart.template.contexts.knowledge.application.KnowledgeService;
import com.quickstart.template.contexts.session.domain.WorkspaceSession;
import com.quickstart.template.contexts.workflow.domain.WorkflowRun;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KnowledgeQueryWorkflowTemplateTest {

    @Test
    @DisplayName("execute should build workflow output from knowledge query response")
    void execute_ShouldBuildWorkflowOutputFromKnowledgeResponse() {
        KnowledgeService knowledgeService = mock(KnowledgeService.class);
        KnowledgeQueryWorkflowTemplate template = new KnowledgeQueryWorkflowTemplate(knowledgeService);

        KnowledgeQueryResponseDTO response = new KnowledgeQueryResponseDTO();
        response.setAnswer("知识库已命中 1 条结果。");
        KnowledgeMatchDTO match = new KnowledgeMatchDTO();
        match.setChunkId(9L);
        response.setMatches(List.of(match));

        when(knowledgeService.query(4L, "workflow")).thenReturn(response);

        WorkflowExecutionResult result = template.execute(new WorkflowExecutionContext(buildRun(), java.util.Map.of("text", "workflow"), "workflow"));

        assertEquals("知识库已命中 1 条结果。", result.summary());
        assertEquals(1, result.output().get("matches"));
    }

    private WorkflowRun buildRun() {
        User user = new User();
        user.setId(3L);
        user.setUsername("workflow");
        user.setEmail("workflow@example.com");
        user.setPassword("encoded");

        Workspace workspace = new Workspace();
        workspace.setId(4L);
        workspace.setSlug("knowledge-workspace");
        workspace.setName("Knowledge Workspace");
        workspace.setOwner(user);

        WorkspaceSession session = new WorkspaceSession();
        session.setId(5L);
        session.setWorkspace(workspace);
        session.setOwner(user);
        session.setTitle("Knowledge Session");

        WorkflowRun run = new WorkflowRun();
        run.setId(6L);
        run.setWorkspace(workspace);
        run.setSession(session);
        run.setOwner(user);
        run.setWorkflowType("knowledge-query");
        run.setStatus("RUNNING");
        return run;
    }
}
