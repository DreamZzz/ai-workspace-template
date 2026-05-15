package com.quickstart.template.platform.provider.ai.text;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
@ConditionalOnProperty(name = "app.ai.text.provider", havingValue = "mock", matchIfMissing = true)
public class MockTextGenerationProvider implements TextGenerationProvider {

    private final String modelName;
    private final int chunkSize;

    public MockTextGenerationProvider(
            @Value("${app.ai.text.mock.model:mock-1}") String modelName,
            @Value("${app.ai.text.mock.chunk-size:24}") int chunkSize
    ) {
        this.modelName = modelName;
        this.chunkSize = Math.max(1, chunkSize);
    }

    @Override
    public String name() {
        return "mock";
    }

    @Override
    public boolean isConfigured() {
        return true;
    }

    @Override
    public boolean isHealthy() {
        return true;
    }

    @Override
    public TextGenerationResponse generate(TextGenerationRequest request) {
        String text = render(request);
        int tokens = Math.max(text.length() / 4, 1);
        return new TextGenerationResponse(text, modelName, tokens, "stop");
    }

    @Override
    public void stream(TextGenerationRequest request, Consumer<TextGenerationChunk> consumer) {
        String text = render(request);
        int index = 0;
        for (int start = 0; start < text.length(); start += chunkSize) {
            int end = Math.min(start + chunkSize, text.length());
            consumer.accept(TextGenerationChunk.delta(text.substring(start, end), index++));
        }
        consumer.accept(TextGenerationChunk.done(index, "stop"));
    }

    private String render(TextGenerationRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("[mock-reply]");
        if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
            sb.append(" system=").append(truncate(request.getSystemPrompt(), 60));
        }
        if (request.getUserPrompt() != null && !request.getUserPrompt().isBlank()) {
            sb.append(" reply-to: ").append(request.getUserPrompt());
        }
        return sb.toString();
    }

    private String truncate(String s, int max) {
        if (s.length() <= max) {
            return s;
        }
        return s.substring(0, max) + "…";
    }
}
