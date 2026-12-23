package com.habibahdev.docsia.conversation.dto.conversation;

import com.habibahdev.docsia.conversation.dto.message.MessageResponse;
import com.habibahdev.docsia.conversation.entity.Conversation;
import com.habibahdev.docsia.conversation.entity.Message;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ConversationResponse(UUID id, Instant createdAt, List<MessageResponse> messages) {
  public static ConversationResponse from(Conversation conversation, List<Message> messages) {
    return new ConversationResponse(
        conversation.getId(),
        conversation.getCreatedAt(),
        messages.stream().map(MessageResponse::from).toList());
  }
}
