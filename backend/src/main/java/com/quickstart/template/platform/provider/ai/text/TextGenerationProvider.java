package com.quickstart.template.platform.provider.ai.text;

import java.util.function.Consumer;

public interface TextGenerationProvider {

    String name();

    boolean isConfigured();

    boolean isHealthy();

    TextGenerationResponse generate(TextGenerationRequest request);

    default void stream(TextGenerationRequest request, Consumer<TextGenerationChunk> consumer) {
        TextGenerationResponse response = generate(request);
        consumer.accept(TextGenerationChunk.delta(response.getText(), 0));
        consumer.accept(TextGenerationChunk.done(1, response.getFinishReason()));
    }
}
