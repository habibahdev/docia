package com.habibahdev.docsia.ingestion.service;

import com.habibahdev.docsia.ingestion.dto.ParsedSection;
import java.nio.file.Path;
import java.util.List;

public interface DocumentationParser {
  List<ParsedSection> parse(Path sourceDir, String pathFilter);
}
