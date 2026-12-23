package com.habibahdev.docsia.conversation.service;

import com.habibahdev.docsia.ai.dto.AnswerResult;
import com.habibahdev.docsia.ai.service.AnswerService;
import com.habibahdev.docsia.conversation.dto.conversation.ConversationResponse;
import com.habibahdev.docsia.conversation.dto.message.MessageResponse;
import com.habibahdev.docsia.conversation.entity.Conversation;
import com.habibahdev.docsia.conversation.entity.Message;
import com.habibahdev.docsia.conversation.entity.enums.MessageRole;
import com.habibahdev.docsia.conversation.exception.ConversationNotFoundException;
import com.habibahdev.docsia.conversation.repository.ConversationRepository;
import com.habibahdev.docsia.conversation.repository.MessageRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ConversationService {
  private final ConversationRepository conversations;
  private final MessageRepository messages;
  private final AnswerService answers;

  public ConversationService(
      ConversationRepository conversations, MessageRepository messages, AnswerService answers) {
    this.conversations = conversations;
    this.messages = messages;
    this.answers = answers;
  }

  public ConversationResponse create() {
    return ConversationResponse.from(conversations.save(new Conversation()), List.of());
  }

  public ConversationResponse get(UUID id) {
    Conversation conversation = find(id);
    return ConversationResponse.from(
        conversation, messages.findByConversationOrderByCreatedAtAsc(conversation));
  }

  public MessageResponse ask(UUID id, String question) {
    Conversation conversation = find(id);
    List<Message> history =
        messages.findTop6ByConversationOrderByCreatedAtDesc(conversation).reversed();
    Message userMessage = new Message(conversation, MessageRole.USER, question, List.of());
    AnswerResult result = answers.answer(question, history);
    Message reply =
        new Message(conversation, MessageRole.ASSISTANT, result.content(), result.sources());
    messages.saveAll(List.of(userMessage, reply));
    return MessageResponse.from(reply);
  }

  public void delete(UUID id) {
    conversations.delete(find(id));
  }

  private Conversation find(UUID id) {
    return conversations.findById(id).orElseThrow(() -> new ConversationNotFoundException(id));
  }
}
