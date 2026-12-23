package com.habibahdev.docsia.conversation.dto.message;

import com.habibahdev.docsia.conversation.dto.MessageSource;
import com.habibahdev.docsia.conversation.entity.Message;
import com.habibahdev.docsia.conversation.entity.enums.MessageRole;
import java.time.Instant;
import java.util.List;

public record MessageResponse(
    MessageRole role, String content, List<MessageSource> sources, Instant createdAt) {
  public static MessageResponse from(Message message) {
    return new MessageResponse(
        message.getRole(), message.getContent(), message.getSources(), message.getCreatedAt());
  }
}
