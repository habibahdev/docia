package com.habibahdev.docsia.search.service;

import com.habibahdev.docsia.ai.service.AiCalls;
import com.habibahdev.docsia.search.config.SearchProperties;
import com.habibahdev.docsia.search.dto.SearchResult;
import com.habibahdev.docsia.search.repository.ChunkSearchRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service
public class SearchService {
  private final EmbeddingModel embeddingModel;
  private final ChunkSearchRepository repository;
  private final SearchProperties properties;

  public SearchService(
      EmbeddingModel embeddingModel,
      ChunkSearchRepository repository,
      SearchProperties properties) {
    this.embeddingModel = embeddingModel;
    this.repository = repository;
    this.properties = properties;
  }

  public List<SearchResult> search(String query) {
    String vector = Arrays.toString(AiCalls.execute(() -> embeddingModel.embed(query)));
    return repository.search(vector, query, properties.minSimilarity(), properties.topK());
  }
}
