package com.habibahdev.docsia.ingestion.config;

import java.nio.file.Path;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ingestion")
public record IngestionProperties(
    Path sourceDir,
    String technology,
    String version,
    String pathFilter,
    int maxChunkChars,
    int batchSize,
    Duration pause) {}
