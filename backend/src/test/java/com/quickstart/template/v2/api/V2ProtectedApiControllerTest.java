package com.quickstart.template.v2.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.account.api.AuthController;
import com.quickstart.template.contexts.account.application.CaptchaService;
import com.quickstart.template.contexts.account.application.DemoLoginService;
import com.quickstart.template.contexts.account.application.UserService;
import com.quickstart.template.contexts.entitlement.api.EntitlementController;
import com.quickstart.template.contexts.entitlement.api.dto.EntitlementStatusDTO;
import com.quickstart.template.contexts.entitlement.application.EntitlementBlockedException;
import com.quickstart.template.contexts.entitlement.application.EntitlementService;
import com.quickstart.template.contexts.artifact.api.ArtifactController;
import com.quickstart.template.contexts.artifact.api.dto.ArtifactContentDTO;
import com.quickstart.template.contexts.artifact.api.dto.ArtifactDTO;
import com.quickstart.template.contexts.artifact.application.ArtifactService;
import com.quickstart.template.contexts.integration.api.IntegrationController;
import com.quickstart.template.contexts.integration.api.dto.IntegrationStatusDTO;
import com.quickstart.template.contexts.integration.application.IntegrationService;
import com.quickstart.template.contexts.knowledge.api.KnowledgeController;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeQueryResponseDTO;
import com.quickstart.template.contexts.knowledge.api.dto.KnowledgeSourceDTO;
import com.quickstart.template.contexts.knowledge.application.KnowledgeService;
import com.quickstart.template.contexts.session.api.SessionController;
import com.quickstart.template.contexts.session.api.dto.SessionDTO;
import com.quickstart.template.contexts.session.application.SessionService;
import com.quickstart.template.contexts.workflow.api.WorkflowIntentController;
import com.quickstart.template.contexts.workflow.api.dto.WorkflowIntentAnalysisDTO;
import com.quickstart.template.contexts.workflow.application.intent.WorkflowIntentAnalysis;
import com.quickstart.template.contexts.workflow.application.intent.WorkflowIntentResponseMapper;
import com.quickstart.template.contexts.workflow.application.intent.WorkflowIntentRouter;
import com.quickstart.template.contexts.workflow.api.WorkflowRunController;
import com.quickstart.template.contexts.workflow.api.dto.RunDTO;
import com.quickstart.template.contexts.workflow.application.WorkflowRunService;
import com.quickstart.template.contexts.workspace.api.WorkspaceController;
import com.quickstart.template.contexts.workspace.api.dto.WorkspaceDTO;
import com.quickstart.template.contexts.workspace.application.WorkspaceService;
import com.quickstart.template.contexts.workspace.domain.Workspace;
import com.quickstart.template.platform.security.CurrentUserService;
import com.quickstart.template.platform.security.JwtUtils;
import com.quickstart.template.platform.security.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({
        WorkspaceController.class,
        SessionController.class,
        WorkflowRunController.class,
        WorkflowIntentController.class,
        EntitlementController.class,
        ArtifactController.class,
        KnowledgeController.class,
        IntegrationController.class
})
@Import(SecurityConfig.class)
class V2ProtectedApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrentUserService currentUserService;

    @MockBean
    private WorkspaceService workspaceService;

    @MockBean
    private SessionService sessionService;

    @MockBean
    private WorkflowRunService workflowRunService;

    @MockBean
    private WorkflowIntentRouter workflowIntentRouter;

    @MockBean
    private WorkflowIntentResponseMapper workflowIntentResponseMapper;

    @MockBean
    private EntitlementService entitlementService;

    @MockBean
    private ArtifactService artifactService;

    @MockBean
    private KnowledgeService knowledgeService;

    @MockBean
    private IntegrationService integrationService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsService userDetailsService;

    // Unused but required because SecurityConfig/Auth stack references them in the slice.
    @MockBean
    private UserService userService;

    @MockBean
    private DemoLoginService demoLoginService;

    @MockBean
    private CaptchaService captchaService;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = buildUser();
        when(currentUserService.getCurrentUser()).thenReturn(Optional.of(currentUser));
    }

    @Test
    @DisplayName("GET /api/v1/workspaces/me should reject anonymous requests")
    void workspace_ShouldRejectAnonymous() throws Exception {
        mockMvc.perform(get("/api/v1/workspaces/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/workspaces/me should return the personal workspace")
    void workspace_ShouldReturnPersonalWorkspace() throws Exception {
        Workspace workspace = buildWorkspace();
        WorkspaceDTO dto = new WorkspaceDTO(
                1L,
                "demo-guest-workspace",
                "Demo Guest Workspace",
                "Default personal workspace",
                true,
                2L,
                LocalDateTime.of(2026, 4, 3, 19, 25, 34),
                LocalDateTime.of(2026, 4, 3, 19, 25, 34)
        );

        when(workspaceService.getOrCreatePersonalWorkspace(currentUser)).thenReturn(workspace);
        when(workspaceService.toDto(workspace)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/workspaces/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("demo-guest-workspace"))
                .andExpect(jsonPath("$.personal").value(true));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("POST /api/v1/sessions should create a workspace session")
    void sessions_ShouldCreateSession() throws Exception {
        when(sessionService.createSession(eq(currentUser), any()))
                .thenReturn(buildSessionDto(9L, "Architecture Session"));

        mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Architecture Session\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.title").value("Architecture Session"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/sessions/{id} should return session detail")
    void sessions_ShouldReturnSessionDetail() throws Exception {
        when(sessionService.getSessionDetail(9L, currentUser.getId()))
                .thenReturn(Optional.of(buildSessionDto(9L, "Architecture Session")));

        mockMvc.perform(get("/api/v1/sessions/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.workspaceId").value(1))
                .andExpect(jsonPath("$.title").value("Architecture Session"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("POST /api/v1/runs should create a run")
    void runs_ShouldCreateRun() throws Exception {
        when(workflowRunService.createRun(eq(currentUser), any()))
                .thenReturn(buildRunDto(12L, "RUNNING", null));

        mockMvc.perform(post("/api/v1/runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":9,\"workflowType\":\"assistant-chat\",\"input\":{\"message\":\"Explain v2\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.workflowType").value("assistant-chat"))
                .andExpect(jsonPath("$.status").value("RUNNING"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("POST /api/v1/runs should return 402 when entitlement blocks the run")
    void runs_ShouldReturnPaymentRequiredWhenQuotaBlocked() throws Exception {
        EntitlementStatusDTO status = new EntitlementStatusDTO();
        status.setWorkspaceId(1L);
        status.setDailyQuota(5);
        status.setUsedToday(5);
        status.setFreeRemaining(0);
        status.setCreditBalance(0);
        status.setAllowed(false);
        status.setBlockingReason("DAILY_QUOTA_EXCEEDED");

        when(workflowRunService.createRun(eq(currentUser), any()))
                .thenThrow(new EntitlementBlockedException("当前 workspace 额度已用尽，请稍后再试。", "DAILY_QUOTA_EXCEEDED", status));
        when(workflowRunService.toBlockedDto(any())).thenCallRealMethod();

        mockMvc.perform(post("/api/v1/runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":9,\"workflowType\":\"assistant-chat\",\"input\":{\"message\":\"Explain v2\"}}"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.allowed").value(false))
                .andExpect(jsonPath("$.blockingReason").value("DAILY_QUOTA_EXCEEDED"))
                .andExpect(jsonPath("$.freeRemaining").value(0));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("POST /api/v1/workflows/intents/analyze should return clarification analysis")
    void workflowIntent_ShouldReturnAnalysis() throws Exception {
        WorkflowIntentAnalysis analysis = new WorkflowIntentAnalysis(
                "CLARIFY",
                "生成一个视频说明",
                Map.of("text", "生成一个视频说明"),
                "async-artifact-generation",
                "系统建议先确认这是一次异步产物生成任务，是否继续？",
                true,
                true,
                null
        );

        WorkflowIntentAnalysisDTO dto = new WorkflowIntentAnalysisDTO();
        dto.setDecision("CLARIFY");
        dto.setSuggestedWorkflowType("async-artifact-generation");
        dto.setNormalizedInput(Map.of("text", "生成一个视频说明"));
        dto.setClarificationQuestion("系统建议先确认这是一次异步产物生成任务，是否继续？");
        dto.setRequiresConfirmation(true);
        dto.setAllowed(true);

        when(workflowIntentRouter.analyze(eq("assistant-chat"), any())).thenReturn(analysis);
        when(workflowIntentResponseMapper.toDto(analysis)).thenReturn(dto);

        mockMvc.perform(post("/api/v1/workflows/intents/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"workflowType\":\"assistant-chat\",\"input\":{\"text\":\"生成一个视频说明\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("CLARIFY"))
                .andExpect(jsonPath("$.suggestedWorkflowType").value("async-artifact-generation"))
                .andExpect(jsonPath("$.requiresConfirmation").value(true));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/entitlements/me should return current workspace entitlement")
    void entitlements_ShouldReturnCurrentStatus() throws Exception {
        EntitlementStatusDTO status = new EntitlementStatusDTO();
        status.setWorkspaceId(1L);
        status.setDailyQuota(5);
        status.setUsedToday(2);
        status.setFreeRemaining(3);
        status.setCreditBalance(1);
        status.setAllowed(true);

        when(entitlementService.getStatusForUser(currentUser)).thenReturn(status);

        mockMvc.perform(get("/api/v1/entitlements/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(1))
                .andExpect(jsonPath("$.dailyQuota").value(5))
                .andExpect(jsonPath("$.freeRemaining").value(3))
                .andExpect(jsonPath("$.creditBalance").value(1));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/runs/{id} should return a completed run with artifacts")
    void runs_ShouldReturnCompletedRun() throws Exception {
        RunDTO run = buildRunDto(12L, "COMPLETED", "Assistant workflow completed.");
        run.setArtifacts(List.of(buildArtifactDto()));

        when(workflowRunService.getRun(currentUser, 12L)).thenReturn(Optional.of(run));

        mockMvc.perform(get("/api/v1/runs/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.summary").value("Assistant workflow completed."))
                .andExpect(jsonPath("$.artifacts[0].artifactType").value("TEXT_RESPONSE"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/artifacts should list generated artifacts")
    void artifacts_ShouldListArtifacts() throws Exception {
        when(artifactService.listArtifacts(currentUser)).thenReturn(List.of(buildArtifactDto()));

        mockMvc.perform(get("/api/v1/artifacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("assistant-chat-result"))
                .andExpect(jsonPath("$[0].artifactType").value("TEXT_RESPONSE"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/artifacts/{id}/content should return artifact body")
    void artifacts_ShouldReturnArtifactContent() throws Exception {
        ArtifactContentDTO dto = new ArtifactContentDTO();
        dto.setArtifactId(44L);
        dto.setName("assistant-chat-result");
        dto.setArtifactType("TEXT_RESPONSE");
        dto.setStorageProvider("local");
        dto.setContentMode("INLINE");
        dto.setContent("Assistant workflow completed.");

        when(artifactService.getArtifactContent(currentUser, 44L)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/artifacts/44/content"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.artifactId").value(44))
                .andExpect(jsonPath("$.storageProvider").value("local"))
                .andExpect(jsonPath("$.content").value("Assistant workflow completed."));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/knowledge/sources should return source list")
    void knowledge_ShouldListSources() throws Exception {
        KnowledgeSourceDTO source = new KnowledgeSourceDTO();
        source.setId(17L);
        source.setWorkspaceId(1L);
        source.setUserId(2L);
        source.setTitle("Platform Notes");
        source.setSourceType("TEXT");
        source.setIngestStatus("READY");
        source.setChunkCount(3);

        when(knowledgeService.listSources(currentUser)).thenReturn(List.of(source));

        mockMvc.perform(get("/api/v1/knowledge/sources"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Platform Notes"))
                .andExpect(jsonPath("$[0].chunkCount").value(3));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("POST /api/v1/knowledge/sources should create a source")
    void knowledge_ShouldCreateSource() throws Exception {
        KnowledgeSourceDTO source = new KnowledgeSourceDTO();
        source.setId(18L);
        source.setWorkspaceId(1L);
        source.setUserId(2L);
        source.setTitle("Playbook");
        source.setSourceType("TEXT");
        source.setIngestStatus("READY");
        source.setChunkCount(2);

        when(knowledgeService.createSource(eq(currentUser), any())).thenReturn(source);

        mockMvc.perform(post("/api/v1/knowledge/sources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Playbook\",\"sourceType\":\"TEXT\",\"content\":\"First\\n\\nSecond\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Playbook"))
                .andExpect(jsonPath("$.ingestStatus").value("READY"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("POST /api/v1/knowledge/query should return the knowledge answer")
    void knowledge_ShouldQuerySources() throws Exception {
        KnowledgeQueryResponseDTO response = new KnowledgeQueryResponseDTO();
        response.setQuery("What can this platform do?");
        response.setAnswer("未检索到可用知识，请先导入资料或更换关键词。");

        when(knowledgeService.query(eq(currentUser), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/knowledge/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"What can this platform do?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.query").value("What can this platform do?"))
                .andExpect(jsonPath("$.answer").value("未检索到可用知识，请先导入资料或更换关键词。"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("GET /api/v1/integrations should list capability statuses")
    void integrations_ShouldListStatuses() throws Exception {
        IntegrationStatusDTO statusDto = new IntegrationStatusDTO();
        statusDto.setCapability("workflow-runtime");
        statusDto.setProviderName("in-process");
        statusDto.setMode("in-process");
        statusDto.setConfigured(true);
        statusDto.setHealthy(true);
        statusDto.setGuidance("当前首版运行时采用持久化事件 + in-process async。");

        when(integrationService.listStatuses()).thenReturn(List.of(statusDto));

        mockMvc.perform(get("/api/v1/integrations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].capability").value("workflow-runtime"))
                .andExpect(jsonPath("$[0].providerName").value("in-process"));
    }

    private User buildUser() {
        User user = new User();
        user.setId(2L);
        user.setUsername("demo_guest");
        user.setDisplayName("Demo Guest");
        user.setEmail("demo-guest@example.com");
        user.setPassword("ignored");
        return user;
    }

    private Workspace buildWorkspace() {
        Workspace workspace = new Workspace();
        workspace.setId(1L);
        workspace.setSlug("demo-guest-workspace");
        workspace.setName("Demo Guest Workspace");
        workspace.setDescription("Default personal workspace");
        workspace.setPersonal(true);
        workspace.setOwner(currentUser);
        return workspace;
    }

    private SessionDTO buildSessionDto(Long id, String title) {
        return new SessionDTO(
                id,
                1L,
                title,
                "ACTIVE",
                "最近一条消息",
                1,
                LocalDateTime.of(2026, 4, 3, 19, 34, 48),
                LocalDateTime.of(2026, 4, 3, 19, 34, 48),
                LocalDateTime.of(2026, 4, 3, 19, 34, 48)
        );
    }

    private RunDTO buildRunDto(Long id, String status, String summary) {
        RunDTO dto = new RunDTO(
                id,
                1L,
                9L,
                "assistant-chat",
                status,
                Map.of("message", "Explain v2"),
                summary,
                null,
                "INLINE",
                "COMPLETED".equals(status) ? "COMPLETED" : "PROCESSING",
                "run-request-12",
                "COMPLETED".equals(status) ? "completed" : "processing",
                null,
                LocalDateTime.of(2026, 4, 3, 19, 37, 33),
                "COMPLETED".equals(status) ? LocalDateTime.of(2026, 4, 3, 19, 37, 33) : null,
                LocalDateTime.of(2026, 4, 3, 19, 37, 33),
                LocalDateTime.of(2026, 4, 3, 19, 37, 33)
        );
        return dto;
    }

    private ArtifactDTO buildArtifactDto() {
        ArtifactDTO dto = new ArtifactDTO();
        dto.setId(1L);
        dto.setWorkspaceId(1L);
        dto.setSessionId(9L);
        dto.setRunId(12L);
        dto.setUserId(2L);
        dto.setName("assistant-chat-result");
        dto.setArtifactType("TEXT_RESPONSE");
        dto.setStatus("READY");
        dto.setStorageProvider("local");
        dto.setContentMode("INLINE");
        dto.setContent("Assistant workflow completed.");
        dto.setCreatedAt(LocalDateTime.of(2026, 4, 3, 19, 37, 33));
        dto.setUpdatedAt(LocalDateTime.of(2026, 4, 3, 19, 37, 33));
        return dto;
    }
}
