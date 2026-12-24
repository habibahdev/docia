package com.habibahdev.docsia.conversation.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.habibahdev.docsia.ai.exception.AiUnavailableException;
import com.habibahdev.docsia.ai.service.AnswerService;
import com.habibahdev.docsia.conversation.entity.Conversation;
import com.habibahdev.docsia.conversation.repository.ConversationRepository;
import com.habibahdev.docsia.conversation.repository.MessageRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ConversationServiceTest {
  private final ConversationRepository conversations = mock(ConversationRepository.class);
  private final MessageRepository messages = mock(MessageRepository.class);
  private final AnswerService answers = mock(AnswerService.class);
  private final ConversationService service =
      new ConversationService(conversations, messages, answers);

  @Test
  void testShouldSavesNothingWhenAiFails() {
    var id = UUID.randomUUID();
    when(conversations.findById(id)).thenReturn(Optional.of(new Conversation()));
    when(answers.answer(anyString(), anyList())).thenThrow(new AiUnavailableException(null));
    assertThatThrownBy(() -> service.ask(id, "question"))
        .isInstanceOf(AiUnavailableException.class);
    verify(messages, never()).saveAll(anyList());
  }
}
