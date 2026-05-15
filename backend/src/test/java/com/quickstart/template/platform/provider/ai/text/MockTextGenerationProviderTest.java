package com.quickstart.template.platform.provider.ai.text;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MockTextGenerationProviderTest {

    private final MockTextGenerationProvider provider = new MockTextGenerationProvider("mock-1", 8);

    @Test
    void name_isMock_andConfigured() {
        assertThat(provider.name()).isEqualTo("mock");
        assertThat(provider.isConfigured()).isTrue();
        assertThat(provider.isHealthy()).isTrue();
    }

    @Test
    void generate_returnsEchoOfUserPrompt() {
        TextGenerationResponse response = provider.generate(
                TextGenerationRequest.builder()
                        .systemPrompt("be brief")
                        .userPrompt("hello world")
                        .build());

        assertThat(response.getText()).contains("hello world");
        assertThat(response.getModel()).isEqualTo("mock-1");
        assertThat(response.getFinishReason()).isEqualTo("stop");
        assertThat(response.getTokensUsed()).isPositive();
    }

    @Test
    void stream_emitsMultipleDeltasAndOneDone() {
        List<TextGenerationChunk> chunks = new ArrayList<>();
        provider.stream(
                TextGenerationRequest.builder().userPrompt("streaming sample text").build(),
                chunks::add);

        assertThat(chunks).isNotEmpty();
        assertThat(chunks.get(chunks.size() - 1).isDone()).isTrue();
        long deltaCount = chunks.stream().filter(c -> !c.isDone()).count();
        assertThat(deltaCount).isGreaterThan(1);
        String reassembled = chunks.stream()
                .filter(c -> !c.isDone())
                .map(TextGenerationChunk::getDelta)
                .reduce("", String::concat);
        assertThat(reassembled).contains("streaming sample text");
    }
}
