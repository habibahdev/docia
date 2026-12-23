package com.habibahdev.docsia.ingestion.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("ingest")
public class IngestionRunner implements ApplicationRunner {
  private final IngestionService ingestion;

  public IngestionRunner(IngestionService ingestion) {
    this.ingestion = ingestion;
  }

  @Override
  public void run(ApplicationArguments args) {
    ingestion.ingest();
  }
}
