package com.habibahdev.docsia.ai.service;

import com.habibahdev.docsia.ai.dto.GeneratedAnswer;
import com.habibahdev.docsia.conversation.entity.Message;
import com.habibahdev.docsia.search.dto.SearchResult;
import java.util.List;

public interface AnswerGenerator {
  GeneratedAnswer generate(String question, List<SearchResult> passages, List<Message> history);
}
