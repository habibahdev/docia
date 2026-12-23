package com.habibahdev.docsia.ai.service;

import com.habibahdev.docsia.ai.dto.AnswerResult;
import com.habibahdev.docsia.ai.dto.GeneratedAnswer;
import com.habibahdev.docsia.conversation.dto.MessageSource;
import com.habibahdev.docsia.conversation.entity.Message;
import com.habibahdev.docsia.search.dto.SearchResult;
import com.habibahdev.docsia.search.service.SearchService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AnswerService {
  private final QueryRewriter rewriter;
  private final SearchService search;
  private final AnswerGenerator generator;

  public AnswerService(QueryRewriter rewriter, SearchService search, AnswerGenerator generator) {
    this.rewriter = rewriter;
    this.search = search;
    this.generator = generator;
  }

  public AnswerResult answer(String question, List<Message> history) {
    List<SearchResult> passages = search.search(rewriter.rewrite(question, history));
    if (passages.isEmpty()) {
      return AnswerResult.notFound();
    }
    GeneratedAnswer answer = generator.generate(question, passages, history);
    if (!answer.answerable()) {
      return AnswerResult.notFound();
    }
    return new AnswerResult(toMarkdown(answer), toSources(passages));
  }

  private String toMarkdown(GeneratedAnswer answer) {
    String title = answer.exampleGenerated() ? "Exemple généré" : "Exemple";
    return "%s\n\n**%s**\n\n```java\n%s\n```"
        .formatted(answer.definition(), title, answer.exampleCode());
  }

  private List<MessageSource> toSources(List<SearchResult> passages) {
    return passages.stream()
        .map(p -> new MessageSource(p.getVersion(), p.getSection(), p.getSourceFile()))
        .distinct()
        .toList();
  }
}
