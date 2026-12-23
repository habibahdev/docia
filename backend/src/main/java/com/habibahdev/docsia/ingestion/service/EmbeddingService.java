package com.habibahdev.docsia.ingestion.service;

import com.habibahdev.docsia.documentation.entity.Chunk;
import com.habibahdev.docsia.documentation.entity.DocumentationVersion;
import com.habibahdev.docsia.documentation.repository.ChunkRepository;
import com.habibahdev.docsia.ingestion.config.IngestionProperties;
import com.habibahdev.docsia.ingestion.exception.IngestionException;
import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {
  private final EmbeddingModel embeddingModel;
  private final ChunkRepository chunks;
  private final IngestionProperties properties;

  public EmbeddingService(
      EmbeddingModel embeddingModel, ChunkRepository chunks, IngestionProperties properties) {
    this.embeddingModel = embeddingModel;
    this.chunks = chunks;
    this.properties = properties;
  }

  public void embedPending(DocumentationVersion version) {
    List<Chunk> batch = nextBatch(version);
    while (!batch.isEmpty()) {
      List<float[]> vectors =
          embeddingModel.embed(
              batch.stream()
                  .map(chunk -> chunk.getSection() + "\n\n" + chunk.getContent())
                  .toList());
      for (int i = 0; i < batch.size(); i++) {
        batch.get(i).assignEmbedding(vectors.get(i));
      }
      chunks.saveAll(batch);
      pause();
      batch = nextBatch(version);
    }
  }

  private List<Chunk> nextBatch(DocumentationVersion version) {
    return chunks.findByVersionAndEmbeddingIsNull(version, Limit.of(properties.batchSize()));
  }

  private void pause() {
    try {
      Thread.sleep(properties.pause());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IngestionException("Ingestion interrupted", e);
    }
  }
}
