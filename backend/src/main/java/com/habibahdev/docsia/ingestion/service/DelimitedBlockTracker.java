package com.habibahdev.docsia.ingestion.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.regex.Pattern;

public class DelimitedBlockTracker {
  private static final Pattern DELIMITER =
      Pattern.compile("(-{4}|\\.{4}|={4,}|\\|===|\\+{4}|/{4}|\\*{4}|_{4})");
  private static final Pattern VERBATIM = Pattern.compile("(-{4}|\\.{4}|\\+{4}|/{4})");
  private final Deque<String> open = new ArrayDeque<>();

  void accept(String line) {
    String value = line.stripTrailing();
    if (value.equals(open.peek())) {
      open.pop();
    } else if (DELIMITER.matcher(value).matches() && insideVerbatim()) {
      open.push(value);
    }
  }

  boolean insideBlock() {
    return !open.isEmpty();
  }

  private boolean insideVerbatim() {
    return insideBlock() && VERBATIM.matcher(open.peek()).matches();
  }
}
