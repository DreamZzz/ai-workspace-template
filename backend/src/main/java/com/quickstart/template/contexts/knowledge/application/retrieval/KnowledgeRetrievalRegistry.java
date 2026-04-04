package com.quickstart.template.contexts.knowledge.application.retrieval;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class KnowledgeRetrievalRegistry {
    private final Map<String, KnowledgeRetrievalProvider> providersByName;
    private final KnowledgeRetrievalProvider defaultProvider;
    private final String selectedProviderName;

    public KnowledgeRetrievalRegistry(
            List<KnowledgeRetrievalProvider> providers,
            @Value("${app.knowledge.retrieval.provider:database}") String selectedProviderName
    ) {
        this.providersByName = new LinkedHashMap<>();
        for (KnowledgeRetrievalProvider provider : providers) {
            providersByName.put(normalize(provider.getProviderName()), provider);
        }
        this.defaultProvider = providersByName.get("database");
        this.selectedProviderName = normalize(selectedProviderName);
    }

    public KnowledgeRetrievalProvider getActiveProvider() {
        KnowledgeRetrievalProvider selectedProvider = providersByName.get(selectedProviderName);
        if (selectedProvider != null) {
            return selectedProvider;
        }
        return defaultProvider != null ? defaultProvider : providersByName.values().stream().findFirst().orElseThrow();
    }

    public String getSelectedProviderName() {
        return selectedProviderName;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "database";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
