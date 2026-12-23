package com.habibahdev.docsia.conversation.exception;

import java.util.UUID;

public class ConversationNotFoundException extends RuntimeException {
  public ConversationNotFoundException(UUID id) {
    super("Conversation introuvable : " + id);
  }
}
