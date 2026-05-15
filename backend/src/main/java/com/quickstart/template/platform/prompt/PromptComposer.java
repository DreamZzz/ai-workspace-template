package com.quickstart.template.platform.prompt;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PromptComposer {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_.-]+)\\s*}}");

    private final PromptVariantSelector defaultSelector;

    public PromptComposer() {
        this(PromptVariantSelector.roundRobin());
    }

    public PromptComposer(PromptVariantSelector defaultSelector) {
        this.defaultSelector = defaultSelector;
    }

    public RenderedPrompt render(PromptTemplate template, Map<String, Object> variables) {
        return render(template, variables, defaultSelector);
    }

    public RenderedPrompt render(PromptTemplate template, Map<String, Object> variables, PromptVariantSelector selector) {
        if (template == null) {
            throw new IllegalArgumentException("template is null");
        }
        Map<String, Object> safeVars = variables == null ? Map.of() : variables;

        String userBase;
        int variantIndex = -1;
        if (template.getVariants() != null && !template.getVariants().isEmpty()) {
            PromptVariantSelector s = selector == null ? defaultSelector : selector;
            variantIndex = s.select(template.getId(), template.getVariants(), safeVars);
            userBase = template.getVariants().get(variantIndex);
        } else {
            userBase = template.getUserTemplate();
        }

        String systemRendered = interpolate(template.getSystemTemplate(), safeVars);
        String userRendered = interpolate(userBase, safeVars);
        return new RenderedPrompt(
                template.getId(),
                systemRendered,
                userRendered,
                template.getDefaultModel(),
                template.getDefaultTemperature(),
                template.getDefaultMaxTokens(),
                variantIndex
        );
    }

    public String interpolate(String template, Map<String, Object> variables) {
        if (template == null || template.isEmpty()) {
            return template;
        }
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            Object value = variables.get(key);
            String replacement = value == null ? "" : value.toString();
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
