package com.habibahdev.docsia.ai.service;

import com.habibahdev.docsia.conversation.entity.Message;
import java.util.List;
import java.util.stream.Collectors;

final class ConversationHistory {
  private ConversationHistory() {}

  static String format(List<Message> history) {
    return history.stream()
        .map(message -> message.getRole() + ": " + message.getContent())
        .collect(Collectors.joining("\n"));
  }
}
