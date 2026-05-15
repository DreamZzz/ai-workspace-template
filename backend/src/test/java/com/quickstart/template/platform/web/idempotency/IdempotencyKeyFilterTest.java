package com.quickstart.template.platform.web.idempotency;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IdempotencyKeyFilterTest {

    private MockMvc mockMvc;
    private InMemoryIdempotentRequestStore store;
    private CountingController controller;

    @BeforeEach
    void setup() {
        store = new InMemoryIdempotentRequestStore(100, 60);
        store.start();
        controller = new CountingController();
        IdempotencyKeyFilter filter = new IdempotencyKeyFilter(
                store, "/api/v1/runs,/api/v1/sessions", 60);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .addFilters(filter)
                .build();
    }

    @Test
    void withoutKey_passesThroughAndDoesNotCache() throws Exception {
        mockMvc.perform(post("/api/v1/runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string("count=1"));

        mockMvc.perform(post("/api/v1/runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(content().string("count=2"));
        assertThat(controller.counter.get()).isEqualTo(2);
    }

    @Test
    void withKey_secondCallReturnsCachedAndDoesNotInvokeHandler() throws Exception {
        mockMvc.perform(post("/api/v1/runs")
                        .header(IdempotencyKeyFilter.HEADER, "abc-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string("count=1"))
                .andExpect(header().doesNotExist(IdempotencyKeyFilter.REPLAY_HEADER));

        mockMvc.perform(post("/api/v1/runs")
                        .header(IdempotencyKeyFilter.HEADER, "abc-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string("count=1"))
                .andExpect(header().string(IdempotencyKeyFilter.REPLAY_HEADER, "true"));

        assertThat(controller.counter.get()).isEqualTo(1);
    }

    @Test
    void outsideEnabledPaths_isNotCachedEvenWithKey() throws Exception {
        mockMvc.perform(post("/api/v1/other")
                        .header(IdempotencyKeyFilter.HEADER, "xyz-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(content().string("count=1"));
        mockMvc.perform(post("/api/v1/other")
                        .header(IdempotencyKeyFilter.HEADER, "xyz-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(content().string("count=2"));
    }

    @Test
    void nonWriteMethod_isNotCached() throws Exception {
        mockMvc.perform(get("/api/v1/runs/health")
                        .header(IdempotencyKeyFilter.HEADER, "ignored"))
                .andExpect(content().string("ok-1"));
        mockMvc.perform(get("/api/v1/runs/health")
                        .header(IdempotencyKeyFilter.HEADER, "ignored"))
                .andExpect(content().string("ok-2"));
    }

    @RestController
    @RequestMapping("/api/v1")
    static class CountingController {
        final AtomicInteger counter = new AtomicInteger(0);
        final AtomicInteger healthCounter = new AtomicInteger(0);

        @PostMapping("/runs")
        String createRun() {
            return "count=" + counter.incrementAndGet();
        }

        @PostMapping("/other")
        String other() {
            return "count=" + counter.incrementAndGet();
        }

        @org.springframework.web.bind.annotation.GetMapping("/runs/health")
        String health() {
            return "ok-" + healthCounter.incrementAndGet();
        }
    }
}
