package com.quickstart.template.platform.prompt;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public interface PromptVariantSelector {

    int select(String templateId, List<String> variants, Map<String, Object> hints);

    static PromptVariantSelector roundRobin() {
        return new PromptVariantSelector() {
            private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();

            @Override
            public int select(String templateId, List<String> variants, Map<String, Object> hints) {
                if (variants == null || variants.isEmpty()) {
                    return -1;
                }
                AtomicInteger counter = counters.computeIfAbsent(templateId, k -> new AtomicInteger());
                int idx = Math.floorMod(counter.getAndIncrement(), variants.size());
                return idx;
            }
        };
    }

    static PromptVariantSelector hashBy(String hintKey) {
        return (templateId, variants, hints) -> {
            if (variants == null || variants.isEmpty()) {
                return -1;
            }
            Object value = hints == null ? null : hints.get(hintKey);
            int hash = value == null ? 0 : value.hashCode();
            return Math.floorMod(hash, variants.size());
        };
    }

    static PromptVariantSelector fixed(int index) {
        return (templateId, variants, hints) -> {
            if (variants == null || variants.isEmpty()) {
                return -1;
            }
            return Math.floorMod(index, variants.size());
        };
    }
}
