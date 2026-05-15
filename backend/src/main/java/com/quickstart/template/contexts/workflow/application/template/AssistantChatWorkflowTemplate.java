package com.quickstart.template.contexts.workflow.application.template;

import com.quickstart.template.platform.prompt.PromptComposer;
import com.quickstart.template.platform.prompt.PromptRegistry;
import com.quickstart.template.platform.prompt.PromptTemplate;
import com.quickstart.template.platform.prompt.RenderedPrompt;
import com.quickstart.template.platform.provider.ai.text.TextGenerationProvider;
import com.quickstart.template.platform.provider.ai.text.TextGenerationRequest;
import com.quickstart.template.platform.provider.ai.text.TextGenerationResponse;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class AssistantChatWorkflowTemplate implements WorkflowExecutionTemplate {

    private static final String PROMPT_ID = "assistant-chat";

    private final TextGenerationProvider textGenerationProvider;
    private final PromptRegistry promptRegistry;
    private final PromptComposer promptComposer;

    public AssistantChatWorkflowTemplate(
            TextGenerationProvider textGenerationProvider,
            PromptRegistry promptRegistry,
            PromptComposer promptComposer
    ) {
        this.textGenerationProvider = textGenerationProvider;
        this.promptRegistry = promptRegistry;
        this.promptComposer = promptComposer;
    }

    @Override
    public String getWorkflowType() {
        return "assistant-chat";
    }

    @Override
    public boolean consumesQuota() {
        return true;
    }

    @Override
    public WorkflowExecutionResult execute(WorkflowExecutionContext context) {
        String inputText = context.inputText() == null ? "" : context.inputText();
        PromptTemplate template = promptRegistry.find(PROMPT_ID)
                .orElseGet(() -> PromptTemplate.builder(PROMPT_ID)
                        .systemTemplate("You are a helpful assistant.")
                        .userTemplate("{{userInput}}")
                        .build());
        RenderedPrompt rendered = promptComposer.render(template, Map.of("userInput", inputText));

        TextGenerationRequest request = TextGenerationRequest.builder()
                .systemPrompt(rendered.getSystemPrompt())
                .userPrompt(rendered.getUserPrompt())
                .model(rendered.getDefaultModel())
                .temperature(rendered.getDefaultTemperature())
                .maxTokens(rendered.getDefaultMaxTokens())
                .build();
        TextGenerationResponse response = textGenerationProvider.generate(request);

        String text = response.getText() == null || response.getText().isBlank()
                ? "Assistant workflow completed."
                : response.getText();

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("provider", textGenerationProvider.name());
        meta.put("promptId", template.getId());
        if (rendered.getVariantIndex() >= 0) {
            meta.put("promptVariant", rendered.getVariantIndex());
        }
        meta.put("model", response.getModel());
        meta.put("tokensEstimated", response.getTokensUsed() != null
                ? response.getTokensUsed() : Math.max(text.length() / 4, 1));
        return WorkflowExecutionResult.assistant(getWorkflowType(), text, meta);
    }
}
