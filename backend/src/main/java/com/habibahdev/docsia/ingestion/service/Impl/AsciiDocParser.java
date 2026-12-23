package com.habibahdev.docsia.ingestion.service.Impl;

import com.habibahdev.docsia.ingestion.dto.ParsedSection;
import com.habibahdev.docsia.ingestion.exception.IngestionException;
import com.habibahdev.docsia.ingestion.service.AsciiDocProcessor;
import com.habibahdev.docsia.ingestion.service.DelimitedBlockTracker;
import com.habibahdev.docsia.ingestion.service.DocumentationParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
public class AsciiDocParser implements DocumentationParser {
  private static final String PAGES = "framework-docs/modules/ROOT/pages";
  private static final Pattern HEADING = Pattern.compile("(={1,6})(.+)");
  private final List<AsciiDocProcessor> processors;

  public AsciiDocParser(List<AsciiDocProcessor> processors) {
    this.processors = processors;
  }

  @Override
  public List<ParsedSection> parse(Path sourceDir, String pathFilter) {
    Path pages = sourceDir.resolve(PAGES);
    try (Stream<Path> files = Files.walk(pages)) {
      return files
          .filter(file -> file.toString().endsWith(".adoc"))
          .map(pages::relativize)
          .filter(page -> pathFilter == null || page.toString().startsWith(pathFilter))
          .sorted()
          .flatMap(page -> parsePage(sourceDir, pages, page).stream())
          .toList();
    } catch (IOException e) {
      throw new IngestionException("Cannot browse " + pages, e);
    }
  }

  private List<ParsedSection> parsePage(Path sourceDir, Path pages, Path page) {
    String content = read(pages.resolve(page));
    for (AsciiDocProcessor processor : processors) {
      content = processor.process(content, sourceDir, page);
    }
    return split(content, page.toString());
  }

  private List<ParsedSection> split(String content, String sourceFile) {
    List<ParsedSection> sections = new ArrayList<>();
    List<String> titles = new ArrayList<>();
    StringBuilder body = new StringBuilder();
    var tracker = new DelimitedBlockTracker();

    for (String line : content.lines().toList()) {
      Matcher heading = HEADING.matcher(line);
      if (!tracker.insideBlock() && heading.matches()) {
        add(sections, titles, sourceFile, body);
        int depth = heading.group(1).length() - 1;
        while (titles.size() > depth) {
          titles.removeLast();
        }
        titles.add(heading.group(2));
      } else {
        body.append(line).append('\n');
        tracker.accept(line);
      }
    }
    add(sections, titles, sourceFile, body);
    return sections;
  }

  private void add(
      List<ParsedSection> sections, List<String> titles, String sourceFile, StringBuilder body) {
    String text = body.toString().strip();
    if (!text.isEmpty()) {
      String path = titles.isEmpty() ? sourceFile : String.join(" > ", titles);
      sections.add(
          new ParsedSection(path.substring(0, Math.min(path.length(), 500)), sourceFile, text));
    }
    body.setLength(0);
  }

  private String read(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new IngestionException("Cannot read " + file, e);
    }
  }
}
