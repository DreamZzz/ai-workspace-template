package com.quickstart.template.contexts.knowledge.infrastructure.persistence;

import com.quickstart.template.contexts.knowledge.domain.KnowledgeChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunk, Long> {
    List<KnowledgeChunk> findAllBySourceIdOrderByChunkIndexAsc(Long sourceId);

    @Query("""
            select chunk
            from KnowledgeChunk chunk
            where chunk.source.workspace.id = :workspaceId
              and lower(chunk.content) like lower(concat('%', :keyword, '%'))
            order by chunk.source.updatedAt desc, chunk.chunkIndex asc
            """)
    List<KnowledgeChunk> searchByWorkspaceAndKeyword(@Param("workspaceId") Long workspaceId, @Param("keyword") String keyword);
}
