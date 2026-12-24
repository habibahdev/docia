package com.habibahdev.docsia.cucumber;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import com.habibahdev.docsia.ai.dto.GeneratedAnswer;
import com.habibahdev.docsia.ai.service.AnswerGenerator;
import com.habibahdev.docsia.ai.service.QueryRewriter;
import com.habibahdev.docsia.conversation.repository.ConversationRepository;
import com.habibahdev.docsia.conversation.repository.MessageRepository;
import com.habibahdev.docsia.documentation.repository.ChunkRepository;
import com.habibahdev.docsia.documentation.repository.DocumentationVersionRepository;
import com.habibahdev.docsia.ingestion.service.DocumentationParser;
import io.cucumber.java.Before;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;

public class Vectors {
  @Autowired private MessageRepository messages;
  @Autowired private ConversationRepository conversations;
  @Autowired private ChunkRepository chunks;
  @Autowired private DocumentationVersionRepository versions;
  @Autowired private EmbeddingModel embeddingModel;
  @Autowired private QueryRewriter rewriter;
  @Autowired private AnswerGenerator generator;
  @Autowired private DocumentationParser parser;

  @Before
  public void resetState() {
    messages.deleteAll();
    conversations.deleteAll();
    chunks.deleteAll();
    versions.deleteAll();
    reset(embeddingModel, rewriter, generator, parser);
    when(embeddingModel.embed(anyString())).thenReturn(ScenarioContext.axis(0));
    when(rewriter.rewrite(anyString(), anyList())).thenAnswer(call -> call.getArgument(0));
    when(generator.generate(anyString(), anyList(), anyList()))
        .thenReturn(new GeneratedAnswer(true, "Une définition.", "class A {}", false));
  }
}
