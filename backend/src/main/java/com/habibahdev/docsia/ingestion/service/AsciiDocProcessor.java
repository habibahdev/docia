package com.habibahdev.docsia.ingestion.service;

import java.nio.file.Path;

public interface AsciiDocProcessor {
  String process(String content, Path sourceDir, Path page);
}
