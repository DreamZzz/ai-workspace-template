package com.quickstart.template.platform.provider.ai.text;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Component
@ConditionalOnProperty(name = "app.ai.text.provider", havingValue = "openai-compatible")
public class OpenAiCompatibleTextGenerationProvider implements TextGenerationProvider {

    private static final Logger log = LoggerFactory.getLogger(OpenAiCompatibleTextGenerationProvider.class);
    private static final String SSE_DONE = "[DONE]";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final String apiKey;
    private final String defaultModel;

    public OpenAiCompatibleTextGenerationProvider(
            @Value("${app.ai.openai.base-url:https://api.openai.com/v1}") String baseUrl,
            @Value("${app.ai.openai.api-key:}") String apiKey,
            @Value("${app.ai.text.openai.model:gpt-4o-mini}") String defaultModel
    ) {
        this.baseUrl = trimTrailingSlash(baseUrl);
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.defaultModel = defaultModel;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String name() {
        return "openai-compatible";
    }

    @Override
    public boolean isConfigured() {
        return StringUtils.hasText(apiKey) && StringUtils.hasText(baseUrl);
    }

    @Override
    public boolean isHealthy() {
        return isConfigured();
    }

    @Override
    public TextGenerationResponse generate(TextGenerationRequest request) {
        if (!isConfigured()) {
            throw new IllegalStateException("openai-compatible provider 未配置 API key 或 base url");
        }
        Map<String, Object> payload = buildPayload(request, false);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, buildHeaders(MediaType.APPLICATION_JSON));
        try {
            String body = restTemplate.postForObject(baseUrl + "/chat/completions", entity, String.class);
            JsonNode root = objectMapper.readTree(body);
            JsonNode choice = root.path("choices").path(0);
            String text = choice.path("message").path("content").asText("");
            String finishReason = choice.path("finish_reason").asText(null);
            String model = root.path("model").asText(request.getModel() == null ? defaultModel : request.getModel());
            Integer tokens = root.path("usage").path("total_tokens").isMissingNode()
                    ? null : root.path("usage").path("total_tokens").asInt();
            return new TextGenerationResponse(text, model, tokens, finishReason);
        } catch (RestClientException | IOException e) {
            throw new RuntimeException("openai-compatible 文本生成失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void stream(TextGenerationRequest request, Consumer<TextGenerationChunk> consumer) {
        if (!isConfigured()) {
            throw new IllegalStateException("openai-compatible provider 未配置 API key 或 base url");
        }
        Map<String, Object> payload = buildPayload(request, true);
        try {
            int[] index = new int[]{0};
            restTemplate.execute(
                    baseUrl + "/chat/completions",
                    HttpMethod.POST,
                    req -> {
                        req.getHeaders().addAll(buildHeaders(MediaType.parseMediaType(MediaType.TEXT_EVENT_STREAM_VALUE)));
                        req.getBody().write(objectMapper.writeValueAsBytes(payload));
                    },
                    response -> {
                        try (BufferedReader reader = new BufferedReader(
                                new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))) {
                            String line;
                            while ((line = reader.readLine()) != null) {
                                if (!line.startsWith("data:")) {
                                    continue;
                                }
                                String payloadLine = line.substring(5).trim();
                                if (payloadLine.isEmpty()) {
                                    continue;
                                }
                                if (SSE_DONE.equals(payloadLine)) {
                                    consumer.accept(TextGenerationChunk.done(index[0], "stop"));
                                    return null;
                                }
                                JsonNode node = objectMapper.readTree(payloadLine);
                                JsonNode choice = node.path("choices").path(0);
                                String delta = choice.path("delta").path("content").asText("");
                                String finishReason = choice.path("finish_reason").isNull() ? null
                                        : choice.path("finish_reason").asText(null);
                                if (!delta.isEmpty()) {
                                    consumer.accept(TextGenerationChunk.delta(delta, index[0]++));
                                }
                                if (finishReason != null) {
                                    consumer.accept(TextGenerationChunk.done(index[0], finishReason));
                                    return null;
                                }
                            }
                        }
                        return null;
                    }
            );
        } catch (RestClientException e) {
            log.warn("openai-compatible stream failed: {}", e.getMessage());
            throw new RuntimeException("openai-compatible 流式生成失败: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> buildPayload(TextGenerationRequest request, boolean stream) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", request.getModel() != null ? request.getModel() : defaultModel);
        payload.put("messages", buildMessages(request));
        if (request.getTemperature() != null) {
            payload.put("temperature", request.getTemperature());
        }
        if (request.getMaxTokens() != null) {
            payload.put("max_tokens", request.getMaxTokens());
        }
        if (stream) {
            payload.put("stream", true);
        }
        return payload;
    }

    private List<Map<String, String>> buildMessages(TextGenerationRequest request) {
        List<Map<String, String>> messages = new java.util.ArrayList<>();
        if (StringUtils.hasText(request.getSystemPrompt())) {
            messages.add(Map.of("role", "system", "content", request.getSystemPrompt()));
        }
        messages.add(Map.of("role", "user", "content", request.getUserPrompt() == null ? "" : request.getUserPrompt()));
        return messages;
    }

    private HttpHeaders buildHeaders(MediaType accept) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(accept));
        headers.setBearerAuth(apiKey);
        return headers;
    }

    private String trimTrailingSlash(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }
}
