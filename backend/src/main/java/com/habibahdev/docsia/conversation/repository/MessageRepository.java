package com.habibahdev.docsia.conversation.repository;

import com.habibahdev.docsia.conversation.entity.Conversation;
import com.habibahdev.docsia.conversation.entity.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {
  List<Message> findByConversationOrderByCreatedAtAsc(Conversation conversation);

  List<Message> findTop6ByConversationOrderByCreatedAtDesc(Conversation conversation);
}
