package com.quickstart.template.contexts.knowledge.application.ingest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnowledgeChunkingServiceTest {

    private final KnowledgeChunkingService service = new KnowledgeChunkingService();

    @Test
    @DisplayName("splitIntoChunks should keep paragraph blocks as separate chunks")
    void splitIntoChunks_ShouldKeepParagraphBlocksSeparate() {
        List<String> chunks = service.splitIntoChunks("第一段内容。\n\n第二段内容。");

        assertEquals(2, chunks.size());
        assertEquals("第一段内容。", chunks.get(0));
        assertEquals("第二段内容。", chunks.get(1));
    }

    @Test
    @DisplayName("splitIntoChunks should fall back to fixed-size chunks for long single blocks")
    void splitIntoChunks_ShouldFallbackToFixedSizeChunks() {
        String longText = "a".repeat(1200);

        List<String> chunks = service.splitIntoChunks(longText);

        assertEquals(3, chunks.size());
        assertEquals(500, chunks.get(0).length());
        assertEquals(500, chunks.get(1).length());
        assertEquals(200, chunks.get(2).length());
    }

    @Test
    @DisplayName("splitIntoChunks should return empty list for blank input")
    void splitIntoChunks_ShouldReturnEmptyListForBlankInput() {
        assertTrue(service.splitIntoChunks("   ").isEmpty());
    }
}
