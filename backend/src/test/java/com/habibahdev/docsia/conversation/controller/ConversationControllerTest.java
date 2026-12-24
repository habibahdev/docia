package com.habibahdev.docsia.conversation.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.habibahdev.docsia.conversation.exception.ConversationNotFoundException;
import com.habibahdev.docsia.conversation.service.ConversationService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ConversationController.class)
public class ConversationControllerTest {
  @Autowired private MockMvc mockMvc;

  @MockitoBean private ConversationService service;

  @Test
  void testShouldRejectBlankQuestion() throws Exception {
    mockMvc
        .perform(
            post("/api/conversations/{id}/messages", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\" \"}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  @Test
  void testShouldReturnsNotFoundForUnknownConversation() throws Exception {
    var id = UUID.randomUUID();
    when(service.get(id)).thenThrow(new ConversationNotFoundException(id));
    mockMvc.perform(get("/api/conversations/{id}", id)).andExpect(status().isNotFound());
  }
}
