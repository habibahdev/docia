package com.habibahdev.docsia.conversation.controller;

import com.habibahdev.docsia.conversation.dto.conversation.ConversationResponse;
import com.habibahdev.docsia.conversation.dto.message.MessageRequest;
import com.habibahdev.docsia.conversation.dto.message.MessageResponse;
import com.habibahdev.docsia.conversation.service.ConversationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {
  private final ConversationService service;

  public ConversationController(ConversationService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<ConversationResponse> create() {
    ConversationResponse created = service.create();
    return ResponseEntity.created(URI.create("/api/conversations/" + created.id())).body(created);
  }

  @GetMapping("/{id}")
  public ConversationResponse get(@PathVariable UUID id) {
    return service.get(id);
  }

  @PostMapping("/{id}/messages")
  public MessageResponse ask(@PathVariable UUID id, @Valid @RequestBody MessageRequest request) {
    return service.ask(id, request.content());
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id) {
    service.delete(id);
  }
}
