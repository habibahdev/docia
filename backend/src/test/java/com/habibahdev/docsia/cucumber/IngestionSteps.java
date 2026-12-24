package com.habibahdev.docsia.cucumber;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.habibahdev.docsia.documentation.repository.ChunkRepository;
import com.habibahdev.docsia.documentation.repository.DocumentationVersionRepository;
import com.habibahdev.docsia.ingestion.dto.ParsedSection;
import com.habibahdev.docsia.ingestion.exception.IngestionException;
import com.habibahdev.docsia.ingestion.service.DocumentationParser;
import com.habibahdev.docsia.ingestion.service.IngestionService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;

public class IngestionSteps {
  @Autowired private IngestionService ingestion;
  @Autowired private DocumentationParser parser;
  @Autowired private EmbeddingModel embeddingModel;
  @Autowired private ChunkRepository chunks;
  @Autowired private DocumentationVersionRepository versions;

  @Given("des sources AsciiDoc lisibles")
  public void readableSources() {
    when(parser.parse(any(), any()))
        .thenReturn(List.of(new ParsedSection("Beans", "beans.adoc", "text")));
    when(embeddingModel.embed(anyList())).thenReturn(List.of(ScenarioContext.axis(0)));
  }

  @Given("des sources AsciiDoc illisibles")
  public void unreadableSources() {
    when(parser.parse(any(), any())).thenThrow(new IngestionException("Unreadable"));
  }

  @When("je lance l'import")
  public void runImport() {
    try {
      ingestion.ingest();
    } catch (IngestionException expected) {
      // the resulting status is checked by the next step
    }
  }

  @Then("la version est {string} avec {int} chunk")
  public void versionState(String status, int count) {
    assertThat(versions.findAll())
        .singleElement()
        .satisfies(version -> assertThat(version.getStatus().name()).isEqualTo(status));
    assertThat(chunks.count()).isEqualTo(count);
  }
}
