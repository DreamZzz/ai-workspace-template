package com.quickstart.template.platform.prompt;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PromptRegistry {

    private static final Logger log = LoggerFactory.getLogger(PromptRegistry.class);

    private final YamlPromptLoader yamlPromptLoader;
    private final String loadPattern;
    private final Map<String, PromptTemplate> templates = new ConcurrentHashMap<>();

    public PromptRegistry(
            YamlPromptLoader yamlPromptLoader,
            @Value("${app.prompts.path:classpath:prompts/*.yaml}") String loadPattern
    ) {
        this.yamlPromptLoader = yamlPromptLoader;
        this.loadPattern = loadPattern;
    }

    @PostConstruct
    public void loadDefaults() {
        List<PromptTemplate> loaded = yamlPromptLoader.loadFromClasspath(loadPattern);
        for (PromptTemplate template : loaded) {
            register(template);
        }
        log.info("PromptRegistry loaded {} templates from {}", loaded.size(), loadPattern);
    }

    public void register(PromptTemplate template) {
        templates.put(template.getId(), template);
    }

    public Optional<PromptTemplate> find(String id) {
        return Optional.ofNullable(templates.get(id));
    }

    public PromptTemplate getOrThrow(String id) {
        PromptTemplate template = templates.get(id);
        if (template == null) {
            throw new IllegalStateException("Prompt template not found: " + id);
        }
        return template;
    }

    public Map<String, PromptTemplate> snapshot() {
        return Map.copyOf(templates);
    }
}
