package com.habibahdev.docsia.ai.dto;

import com.habibahdev.docsia.conversation.dto.MessageSource;
import java.util.List;

public record AnswerResult(String content, List<MessageSource> sources) {
  public static AnswerResult notFound() {
    return new AnswerResult("Information absente de la documentation indexée.", List.of());
  }
}
