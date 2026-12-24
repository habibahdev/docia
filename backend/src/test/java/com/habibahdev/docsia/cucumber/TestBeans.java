package com.habibahdev.docsia.cucumber;

import static org.mockito.Mockito.mock;

import com.habibahdev.docsia.ai.service.AnswerGenerator;
import com.habibahdev.docsia.ai.service.QueryRewriter;
import com.habibahdev.docsia.ingestion.service.DocumentationParser;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration
public class TestBeans {
  @Bean
  @ServiceConnection
  PostgreSQLContainer postgres() {
    return new PostgreSQLContainer(
        DockerImageName.parse("pgvector/pgvector:pg17").asCompatibleSubstituteFor("postgres"));
  }

  @Bean
  @Primary
  EmbeddingModel fakeEmbeddingModel() {
    return mock(EmbeddingModel.class);
  }

  @Bean
  @Primary
  QueryRewriter fakeRewriter() {
    return mock(QueryRewriter.class);
  }

  @Bean
  @Primary
  AnswerGenerator fakeGenerator() {
    return mock(AnswerGenerator.class);
  }

  @Bean
  @Primary
  DocumentationParser fakeParser() {
    return mock(DocumentationParser.class);
  }
}
