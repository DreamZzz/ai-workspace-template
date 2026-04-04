package com.quickstart.template.contexts.knowledge.application.ingest;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class KnowledgeChunkingService {
    private static final int DEFAULT_CHUNK_SIZE = 500;

    public List<String> splitIntoChunks(String content) {
        String normalized = content == null ? "" : content.trim().replace("\r", "");
        if (normalized.isBlank()) {
            return List.of();
        }

        List<String> rawChunks = new ArrayList<>();
        for (String block : normalized.split("\n\\s*\n")) {
            String cleaned = block.trim().replaceAll("\\s+", " ");
            if (!cleaned.isBlank()) {
                rawChunks.add(cleaned);
            }
        }

        if (!rawChunks.isEmpty() && !shouldFallbackToFixedSize(rawChunks)) {
            return rawChunks;
        }

        List<String> fallbackChunks = new ArrayList<>();
        for (int start = 0; start < normalized.length(); start += DEFAULT_CHUNK_SIZE) {
            fallbackChunks.add(normalized.substring(start, Math.min(start + DEFAULT_CHUNK_SIZE, normalized.length())));
        }
        return fallbackChunks;
    }

    private boolean shouldFallbackToFixedSize(List<String> rawChunks) {
        return rawChunks.size() == 1 && rawChunks.get(0).length() > DEFAULT_CHUNK_SIZE;
    }
}
