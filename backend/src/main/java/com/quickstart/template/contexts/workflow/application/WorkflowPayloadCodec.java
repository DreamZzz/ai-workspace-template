package com.quickstart.template.contexts.workflow.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class WorkflowPayloadCodec {
    private final ObjectMapper objectMapper;

    public WorkflowPayloadCodec(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> sanitizeInput(Map<String, Object> input) {
        Map<String, Object> sanitized = new LinkedHashMap<>();
        if (input != null) {
            sanitized.putAll(input);
        }

        if (!sanitized.containsKey("text")) {
            Object inferred = firstNonBlank(input, "message", "inputText", "query", "content");
            if (inferred != null) {
                sanitized.put("text", inferred);
            }
        }

        sanitized.putIfAbsent("text", "");
        return sanitized;
    }

    public String extractInputText(Map<String, Object> input) {
        Object candidate = firstNonBlank(input, "text", "inputText", "message", "query", "content");
        return candidate == null ? "" : String.valueOf(candidate).trim();
    }

    public String writeJson(Object value) {
        if (value == null) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            return null;
        }
    }

    public Map<String, Object> readJsonMap(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception exception) {
            return null;
        }
    }

    private Object firstNonBlank(Map<String, Object> input, String... keys) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        for (String key : keys) {
            Object value = input.get(key);
            if (value != null && !String.valueOf(value).trim().isBlank()) {
                return value;
            }
        }

        return null;
    }
}
