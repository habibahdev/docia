package com.habibahdev.docsia.ingestion.service.Impl;

import com.habibahdev.docsia.ingestion.exception.IngestionException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.habibahdev.docsia.ingestion.service.AsciiDocProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class CodeIncludeResolver implements AsciiDocProcessor {
  private static final Logger LOGGER = LoggerFactory.getLogger(CodeIncludeResolver.class);
  private static final Pattern MACRO =
      Pattern.compile("(?m)^include-code::\\./([\\w./-]+)\\[(.*)]$");
  private static final Pattern TAG = Pattern.compile("tag=([\\w-]+)");
  private static final String EXAMPLES = "framework-docs/src/main/java/org/springframework/docs";

  @Override
  public String process(String content, Path sourceDir, Path page) {
    String folder = page.toString().replace(".adoc", "").replace("-", "");
    Path directory = sourceDir.resolve(EXAMPLES).resolve(folder);
    return MACRO
        .matcher(content)
        .replaceAll(
            match ->
                Matcher.quoteReplacement(
                    render(directory.resolve(match.group(1) + ".java"), match.group(2))));
  }

  private String render(Path file, String attributes) {
    if (!Files.exists(file)) {
      LOGGER.warn("Example not found: {}", file);
      return "";
    }
    try {
      Matcher tag = TAG.matcher(attributes);
      String code = extract(Files.readString(file), tag.find() ? tag.group(1) : null);
      return "[source,java]\n----\n" + code + "\n----";
    } catch (IOException e) {
      throw new IngestionException("Cannot read " + file, e);
    }
  }

  private String extract(String code, String tag) {
    if (tag != null) {
      int start = code.indexOf("tag::" + tag + "[]");
      int end = code.indexOf("end::" + tag + "[]");
      if (start >= 0 && end > start) {
        code = code.substring(code.indexOf('\n', start) + 1, code.lastIndexOf('\n', end) + 1);
      }
    } else if (code.contains("package ")) {
      code = code.substring(code.indexOf("package "));
    }
    return code.lines()
        .filter(line -> line.contains("tag::") && !line.contains("end::"))
        .collect(Collectors.joining("\n"))
        .stripIndent()
        .strip();
  }
}
