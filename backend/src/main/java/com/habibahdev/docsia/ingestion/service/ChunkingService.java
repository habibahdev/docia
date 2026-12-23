package com.habibahdev.docsia.ingestion.service;

import com.habibahdev.docsia.ingestion.config.IngestionProperties;
import com.habibahdev.docsia.ingestion.dto.ParsedSection;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ChunkingService {
  private final int maxChars;

  public ChunkingService(IngestionProperties properties) {
    this.maxChars = properties.maxChunkChars();
  }

  public List<ParsedSection> chunk(ParsedSection section) {
    List<ParsedSection> chunks = new ArrayList<>();
    StringBuilder current = new StringBuilder();
    for (String block : blocks(section.content())) {
      if (!current.isEmpty() && current.length() + block.length() > maxChars) {
        chunks.add(toChunk(section, current));
        current.setLength(0);
      }
      current.append(block).append("\n\n");
    }
    if (!current.isEmpty()) {
      chunks.add(toChunk(section, current));
    }
    return chunks;
  }

  private List<String> blocks(String content) {
    List<String> blocks = new ArrayList<>();
    StringBuilder block = new StringBuilder();
    var tracker = new DelimitedBlockTracker();

    for (String line : content.lines().toList()) {
      tracker.accept(line);
      if (line.isBlank() && !tracker.insideBlock()) {
        flush(blocks, block);
      } else {
        block.append(line).append('\n');
      }
    }
    flush(blocks, block);
    return blocks;
  }

  private void flush(List<String> blocks, StringBuilder block) {
    if (!block.isEmpty()) {
      blocks.add(block.toString().strip());
      block.setLength(0);
    }
  }

  private ParsedSection toChunk(ParsedSection section, StringBuilder content) {
    return new ParsedSection(section.section(), section.sourceFile(), content.toString().strip());
  }
}
