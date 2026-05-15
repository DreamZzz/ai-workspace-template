package com.quickstart.template.platform.prompt;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PromptComposerTest {

    private final PromptComposer composer = new PromptComposer();

    @Test
    void interpolate_replacesPlaceholders() {
        String out = composer.interpolate("Hello {{name}}, you have {{count}} messages", Map.of("name", "Sam", "count", 3));
        assertThat(out).isEqualTo("Hello Sam, you have 3 messages");
    }

    @Test
    void interpolate_missingKey_becomesEmpty() {
        String out = composer.interpolate("[{{missing}}]", Map.of());
        assertThat(out).isEqualTo("[]");
    }

    @Test
    void render_appliesVariablesToSystemAndUserTemplates() {
        PromptTemplate template = PromptTemplate.builder("greet")
                .systemTemplate("Greet politely in {{lang}}.")
                .userTemplate("Say hi to {{name}}.")
                .build();
        RenderedPrompt rendered = composer.render(template, Map.of("lang", "English", "name", "Alex"));
        assertThat(rendered.getSystemPrompt()).isEqualTo("Greet politely in English.");
        assertThat(rendered.getUserPrompt()).isEqualTo("Say hi to Alex.");
        assertThat(rendered.getVariantIndex()).isEqualTo(-1);
    }

    @Test
    void render_pickVariantWhenAvailable() {
        PromptTemplate template = PromptTemplate.builder("v")
                .systemTemplate("sys")
                .variants(List.of("A {{x}}", "B {{x}}", "C {{x}}"))
                .build();
        PromptComposer fixedComposer = new PromptComposer(PromptVariantSelector.fixed(1));
        RenderedPrompt rendered = fixedComposer.render(template, Map.of("x", "1"));
        assertThat(rendered.getUserPrompt()).isEqualTo("B 1");
        assertThat(rendered.getVariantIndex()).isEqualTo(1);
    }

    @Test
    void roundRobin_cyclesAcrossCalls() {
        PromptTemplate template = PromptTemplate.builder("rr")
                .variants(List.of("X", "Y", "Z"))
                .build();
        PromptVariantSelector rr = PromptVariantSelector.roundRobin();
        PromptComposer c = new PromptComposer(rr);
        assertThat(c.render(template, Map.of()).getVariantIndex()).isEqualTo(0);
        assertThat(c.render(template, Map.of()).getVariantIndex()).isEqualTo(1);
        assertThat(c.render(template, Map.of()).getVariantIndex()).isEqualTo(2);
        assertThat(c.render(template, Map.of()).getVariantIndex()).isEqualTo(0);
    }
}
