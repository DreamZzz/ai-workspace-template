package com.quickstart.template.platform.prompt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class YamlPromptLoader {

    private static final Logger log = LoggerFactory.getLogger(YamlPromptLoader.class);

    public List<PromptTemplate> loadFromClasspath(String pattern) {
        List<PromptTemplate> templates = new ArrayList<>();
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            Resource[] resources = resolver.getResources(pattern);
            for (Resource resource : resources) {
                try (InputStream in = resource.getInputStream()) {
                    PromptTemplate template = parse(in, resource.getFilename());
                    if (template != null) {
                        templates.add(template);
                    }
                } catch (IOException e) {
                    log.warn("Failed to read prompt resource {}: {}", resource.getFilename(), e.getMessage());
                }
            }
        } catch (IOException e) {
            log.warn("Failed to scan prompt resources {}: {}", pattern, e.getMessage());
        }
        return templates;
    }

    @SuppressWarnings("unchecked")
    public PromptTemplate parse(InputStream input, String sourceName) {
        Yaml yaml = new Yaml();
        Map<String, Object> data = yaml.load(input);
        if (data == null) {
            return null;
        }
        String id = asString(data.get("id"));
        if (id == null || id.isBlank()) {
            log.warn("Prompt {} missing id, skipping", sourceName);
            return null;
        }
        PromptTemplate.Builder builder = PromptTemplate.builder(id)
                .description(asString(data.get("description")))
                .systemTemplate(asString(data.get("system")))
                .userTemplate(asString(data.get("user")))
                .defaultModel(asString(data.get("model")));
        Object variants = data.get("variants");
        if (variants instanceof List) {
            List<String> list = new ArrayList<>();
            for (Object v : (List<Object>) variants) {
                if (v != null) {
                    list.add(v.toString());
                }
            }
            builder.variants(list);
        }
        Object temperature = data.get("temperature");
        if (temperature instanceof Number) {
            builder.defaultTemperature(((Number) temperature).doubleValue());
        }
        Object maxTokens = data.get("maxTokens");
        if (maxTokens instanceof Number) {
            builder.defaultMaxTokens(((Number) maxTokens).intValue());
        }
        return builder.build();
    }

    private String asString(Object value) {
        return value == null ? null : value.toString();
    }
}
