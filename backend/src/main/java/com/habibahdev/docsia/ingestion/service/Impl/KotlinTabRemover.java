package com.habibahdev.docsia.ingestion.service.Impl;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.habibahdev.docsia.ingestion.service.AsciiDocProcessor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class KotlinTabRemover implements AsciiDocProcessor {
  @Override
  public String process(String content, Path sourceDir, Path page) {
    List<String> kept = new ArrayList<>();
    boolean skipping = false;
    boolean inCode = false;
    for (String line : content.lines().toList()) {
      if (line.equals("Kotlin::")) {
        skipping = true;
      } else if (skipping && !inCode && (line.matches("\\w+::") || line.matches("={4,}"))) {
        skipping = false;
      }
      if (!skipping) {
        kept.add(line);
      } else if (line.equals("----")) {
        inCode = !inCode;
      }
    }
    return String.join("\n", kept);
  }
}
