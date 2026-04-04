package com.quickstart.template.contexts.workflow.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WorkflowPayloadCodecTest {

    private final WorkflowPayloadCodec codec = new WorkflowPayloadCodec(new ObjectMapper());

    @Test
    @DisplayName("sanitizeInput should infer text from fallback fields")
    void sanitizeInput_ShouldInferTextFromFallbackFields() {
        Map<String, Object> sanitized = codec.sanitizeInput(Map.of("message", "hello workflow"));

        assertEquals("hello workflow", sanitized.get("message"));
        assertEquals("hello workflow", sanitized.get("text"));
    }

    @Test
    @DisplayName("extractInputText should use fallback order and trim whitespace")
    void extractInputText_ShouldUseFallbackOrderAndTrimWhitespace() {
        assertEquals("from-text", codec.extractInputText(Map.of("text", "  from-text  ", "message", "fallback")));
        assertEquals("from-query", codec.extractInputText(Map.of("query", " from-query ")));
        assertEquals("", codec.extractInputText(Map.of("content", "   ")));
    }

    @Test
    @DisplayName("writeJson and readJsonMap should round-trip map payloads")
    void writeJsonAndReadJsonMap_ShouldRoundTripPayloads() {
        String json = codec.writeJson(Map.of("workflowType", "assistant-chat", "text", "hello"));

        Map<String, Object> decoded = codec.readJsonMap(json);

        assertEquals("assistant-chat", decoded.get("workflowType"));
        assertEquals("hello", decoded.get("text"));
        assertNull(codec.readJsonMap("not-json"));
    }
}
