package com.quickstart.template.contexts.analytics.api;

import com.quickstart.template.contexts.account.domain.User;
import com.quickstart.template.contexts.analytics.api.dto.AnalyticsIngestResponseDTO;
import com.quickstart.template.contexts.analytics.application.AnalyticsEventService;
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

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnalyticsEventController.class)
@Import(SecurityConfig.class)
class AnalyticsEventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrentUserService currentUserService;

    @MockBean
    private AnalyticsEventService analyticsEventService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(11L);
        user.setUsername("demo_guest");
        when(currentUserService.getCurrentUser()).thenReturn(Optional.of(user));
    }

    @Test
    @DisplayName("analytics endpoints should reject anonymous requests")
    void analytics_ShouldRejectAnonymous() throws Exception {
        mockMvc.perform(post("/api/v1/analytics/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventName\":\"auth_login\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("single analytics event should return accepted response")
    void analytics_ShouldAcceptSingleEvent() throws Exception {
        AnalyticsIngestResponseDTO response = new AnalyticsIngestResponseDTO();
        response.setMessage("accepted");
        response.setAcceptedCount(1);
        response.setProviderName("log");
        when(analyticsEventService.ingest(any(), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/analytics/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventName\":\"auth_login\",\"properties\":{\"method\":\"demo\"}}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.acceptedCount").value(1))
                .andExpect(jsonPath("$.providerName").value("log"));
    }

    @Test
    @WithMockUser(username = "demo_guest")
    @DisplayName("batch analytics event should return accepted response")
    void analytics_ShouldAcceptBatchEvents() throws Exception {
        AnalyticsIngestResponseDTO response = new AnalyticsIngestResponseDTO();
        response.setMessage("accepted");
        response.setAcceptedCount(2);
        response.setProviderName("log");
        when(analyticsEventService.ingestBatch(any(), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/analytics/events/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"events\":[{\"eventName\":\"workspace_open\"},{\"eventName\":\"run_create\"}]}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.acceptedCount").value(2));
    }
}
