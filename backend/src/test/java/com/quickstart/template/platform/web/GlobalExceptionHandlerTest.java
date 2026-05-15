package com.quickstart.template.platform.web;

import com.quickstart.template.contexts.entitlement.api.dto.EntitlementStatusDTO;
import com.quickstart.template.contexts.entitlement.application.EntitlementBlockedException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SampleController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .addFilters(new RequestIdFilter())
                .build();
    }

    @Test
    void validationError_returnsStandardResponseWithFields() throws Exception {
        mockMvc.perform(post("/_test/echo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(jsonPath("$.fields[0].field").value("name"));
    }

    @Test
    void illegalArgument_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/_test/illegal"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("bad input"));
    }

    @Test
    void entitlementBlocked_returns402WithDetails() throws Exception {
        mockMvc.perform(get("/_test/blocked"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.code").value("ENTITLEMENT_BLOCKED"))
                .andExpect(jsonPath("$.details.blockingReason").value("no_quota"))
                .andExpect(jsonPath("$.details.status.dailyQuota").value(10));
    }

    @Test
    void accessDenied_returns403() throws Exception {
        mockMvc.perform(get("/_test/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void unknownException_returns500AndKeepsRequestIdHeader() throws Exception {
        mockMvc.perform(get("/_test/boom")
                        .header(RequestIdFilter.HEADER, "req-fixed-1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.requestId").value("req-fixed-1"))
                .andExpect(header().string(RequestIdFilter.HEADER, "req-fixed-1"));
    }

    @RestController
    @RequestMapping("/_test")
    static class SampleController {

        @PostMapping("/echo")
        EchoBody echo(@Valid @RequestBody EchoBody body) {
            return body;
        }

        @org.springframework.web.bind.annotation.GetMapping("/illegal")
        void illegal() {
            throw new IllegalArgumentException("bad input");
        }

        @org.springframework.web.bind.annotation.GetMapping("/blocked")
        void blocked() {
            EntitlementStatusDTO status = new EntitlementStatusDTO();
            status.setWorkspaceId(1L);
            status.setDailyQuota(10);
            status.setUsedToday(10);
            status.setFreeRemaining(0);
            status.setCreditBalance(0);
            throw new EntitlementBlockedException("quota used", "no_quota", status);
        }

        @org.springframework.web.bind.annotation.GetMapping("/forbidden")
        void forbidden() {
            throw new AccessDeniedException("denied");
        }

        @org.springframework.web.bind.annotation.GetMapping("/boom")
        void boom() {
            throw new RuntimeException("unexpected");
        }
    }

    static class EchoBody {
        @NotBlank
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
