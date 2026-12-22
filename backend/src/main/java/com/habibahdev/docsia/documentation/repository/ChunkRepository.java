package com.habibahdev.docsia.documentation.repository;

import com.habibahdev.docsia.documentation.entity.Chunk;
import com.habibahdev.docsia.documentation.entity.DocumentationVersion;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChunkRepository extends JpaRepository<Chunk,Long> {
    boolean existsByVersion(DocumentationVersion version);
    List<Chunk> findByVersionAndEmbeddingIsNull(DocumentationVersion version, Limit limit);
}
