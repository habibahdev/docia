package com.habibahdev.docsia.conversation.repository;

import com.habibahdev.docsia.conversation.entity.Conversation;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {}
