package com.habibahdev.docsia.ingestion.service;

import com.habibahdev.docsia.documentation.entity.Chunk;
import com.habibahdev.docsia.documentation.entity.DocumentationVersion;
import com.habibahdev.docsia.documentation.entity.enums.IndexingStatus;
import com.habibahdev.docsia.documentation.repository.ChunkRepository;
import com.habibahdev.docsia.documentation.repository.DocumentationVersionRepository;
import com.habibahdev.docsia.ingestion.config.IngestionProperties;
import com.habibahdev.docsia.ingestion.exception.IngestionException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class IngestionService {
  private final DocumentationParser parser;
  private final ChunkingService chunking;
  private final EmbeddingService embedding;
  private final DocumentationVersionRepository versions;
  private final ChunkRepository chunks;
  private final IngestionProperties properties;

  public IngestionService(
      DocumentationParser parser,
      ChunkingService chunking,
      EmbeddingService embedding,
      DocumentationVersionRepository versions,
      ChunkRepository chunks,
      IngestionProperties properties) {
    this.parser = parser;
    this.chunking = chunking;
    this.embedding = embedding;
    this.versions = versions;
    this.chunks = chunks;
    this.properties = properties;
  }

  public void ingest() {
    DocumentationVersion version = findOrCreateVersion();
    if (version.getStatus() == IndexingStatus.READY) {
      return;
    }
    version.startIndexing();
    version = versions.save(version);
    try {
      if (!chunks.existsByVersion(version)) {
        storeChunks(version);
      }
      embedding.embedPending(version);
      version.markReady();
      versions.save(version);
    } catch (RuntimeException e) {
      version.markFailed();
      versions.save(version);
      throw e;
    }
  }

  private DocumentationVersion findOrCreateVersion() {
    return versions
        .findByTechnologyAndVersion(properties.technology(), properties.version())
        .orElseGet(
            () ->
                versions.save(
                    new DocumentationVersion(properties.technology(), properties.version())));
  }

  private void storeChunks(DocumentationVersion version) {
    List<Chunk> parsed =
        parser.parse(properties.sourceDir(), properties.pathFilter()).stream()
            .flatMap(section -> chunking.chunk(section).stream())
            .map(part -> new Chunk(version, part.section(), part.sourceFile(), part.content()))
            .toList();
    if (parsed.isEmpty()) {
      throw new IngestionException("No content found in " + properties.sourceDir());
    }
    chunks.saveAll(parsed);
  }
}
