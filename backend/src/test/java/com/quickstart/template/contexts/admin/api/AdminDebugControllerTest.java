package com.quickstart.template.contexts.admin.api;

import com.quickstart.template.contexts.admin.api.dto.AdminRunSummaryDTO;
import com.quickstart.template.contexts.admin.api.dto.AdminSystemSummaryDTO;
import com.quickstart.template.contexts.admin.application.AdminDebugService;
import com.quickstart.template.platform.admin.AdminAccessService;
import com.quickstart.template.platform.security.JwtUtils;
import com.quickstart.template.platform.security.SecurityConfig;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminDebugController.class)
@Import(SecurityConfig.class)
class AdminDebugControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminDebugService adminDebugService;

    @MockBean
    private AdminAccessService adminAccessService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    void admin_ShouldRejectAnonymous() throws Exception {
        mockMvc.perform(get("/api/v1/admin/system/summary"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "demo_guest")
    void admin_ShouldRejectMissingAdminAccess() throws Exception {
        when(adminAccessService.hasAccess(any())).thenReturn(false);

        mockMvc.perform(get("/api/v1/admin/system/summary"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Admin access required"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    void admin_ShouldReturnSummaryAndRecentRuns() throws Exception {
        when(adminAccessService.hasAccess(eq("secret-123"))).thenReturn(true);

        AdminSystemSummaryDTO summary = new AdminSystemSummaryDTO();
        summary.setGeneratedAt(LocalDateTime.of(2026, 4, 8, 22, 5));
        summary.setTotalRuns(12L);
        summary.setAnalyticsProvider("log");
        summary.setWorkflowRuntimeMode("in-process");
        when(adminDebugService.buildSystemSummary()).thenReturn(summary);

        AdminRunSummaryDTO run = new AdminRunSummaryDTO();
        run.setId(99L);
        run.setOwnerId(7L);
        run.setOwnerUsername("demo_guest");
        run.setWorkflowType("assistant-chat");
        run.setStatus("COMPLETED");
        when(adminDebugService.listRecentRuns(anyInt(), isNull())).thenReturn(List.of(run));

        mockMvc.perform(get("/api/v1/admin/system/summary")
                        .header("X-Admin-Secret", "secret-123")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRuns").value(12))
                .andExpect(jsonPath("$.analyticsProvider").value("log"));

        mockMvc.perform(get("/api/v1/admin/workflows/recent-runs")
                        .header("X-Admin-Secret", "secret-123")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(99))
                .andExpect(jsonPath("$[0].ownerUsername").value("demo_guest"))
                .andExpect(jsonPath("$[0].workflowType").value("assistant-chat"));
    }
}
