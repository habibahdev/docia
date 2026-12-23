package com.habibahdev.docsia.ai.service;

import com.habibahdev.docsia.conversation.entity.Message;
import java.util.List;
import java.util.stream.Collectors;

final class ConversationHistory {
  private static final int MAX_MESSAGE_CHARS = 600;

  private ConversationHistory() {}

  static String format(List<Message> history) {
    return history.stream()
        .map(message -> message.getRole() + ": " + truncate(message.getContent()))
        .collect(Collectors.joining("\n"));
  }

  private static String truncate(String content) {
    return content.length() <= MAX_MESSAGE_CHARS
        ? content
        : content.substring(0, MAX_MESSAGE_CHARS) + "...";
  }
}
