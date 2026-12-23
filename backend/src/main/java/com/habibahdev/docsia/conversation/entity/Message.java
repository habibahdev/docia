package com.habibahdev.docsia.conversation.entity;

import com.habibahdev.docsia.conversation.dto.MessageSource;
import com.habibahdev.docsia.conversation.entity.enums.MessageRole;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "message")
public class Message {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "conversation_id", nullable = false)
  private Conversation conversation;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private MessageRole role;

  @Column(nullable = false, columnDefinition = "text")
  private String content;

  @JdbcTypeCode(SqlTypes.JSON)
  private List<MessageSource> sources;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected Message() {}

  public Message(
      Conversation conversation, MessageRole role, String content, List<MessageSource> sources) {
    this.conversation = Objects.requireNonNull(conversation);
    this.role = Objects.requireNonNull(role);
    this.content = Objects.requireNonNull(content);
    this.sources = sources == null ? List.of() : List.copyOf(sources);
  }

  public Long getId() {
    return id;
  }

  public Conversation getConversation() {
    return conversation;
  }

  public MessageRole getRole() {
    return role;
  }

  public String getContent() {
    return content;
  }

  public List<MessageSource> getSources() {
    return sources;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
