package com.habibahdev.docsia.ai.service;

import com.habibahdev.docsia.conversation.entity.Message;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class QueryRewriter {
  private static final String INSTRUCTIONS =
      """
            Turn the last question into a short standalone English
            search query for the Spring Framework documentation. Use
            the history to resolve references.
            Keep class and annotation names (example: "service annotation"
            gives "@Service").
            Return only the query.
            """;
  private final ChatClient client;

  public QueryRewriter(ChatClient.Builder builder) {
    this.client = builder.build();
  }

  public String rewrite(String question, List<Message> history) {
    return AiCalls.execute(
        () ->
            client
                .prompt()
                .system(INSTRUCTIONS)
                .user(
                    "History:\n" + ConversationHistory.format(history) + "\nQuestion: " + question)
                .call()
                .content());
  }
}
