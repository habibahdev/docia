package com.habibahdev.docsia.cucumber;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.habibahdev.docsia.ai.exception.AiQuotaExceededException;
import com.habibahdev.docsia.ai.service.AnswerGenerator;
import com.habibahdev.docsia.conversation.entity.Message;
import com.habibahdev.docsia.conversation.repository.MessageRepository;
import com.habibahdev.docsia.documentation.entity.Chunk;
import com.habibahdev.docsia.documentation.entity.DocumentationVersion;
import com.habibahdev.docsia.documentation.repository.ChunkRepository;
import com.habibahdev.docsia.documentation.repository.DocumentationVersionRepository;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

public class ChatSteps {
  @Autowired private MockMvc mvc;
  @Autowired private ChunkRepository chunks;
  @Autowired private DocumentationVersionRepository versions;
  @Autowired private MessageRepository messages;
  @Autowired private EmbeddingModel embeddingModel;
  @Autowired private AnswerGenerator generator;

  private String conversationId;
  private MockHttpServletResponse response;

  @Given("la documentation indexée")
  public void indexedDocumentation() {
    var version = new DocumentationVersion("spring-framework", "6.1.x");
    version.markReady();
    version = versions.save(version);
    var chunk = new Chunk(version, "Beans", "beans.adoc", "The @Service annotation");
    chunk.assignEmbedding(ScenarioContext.axis(0));
    chunks.save(chunk);
  }

  @Given("une conversation")
  public void aConversation() throws Exception {
    perform(post("/api/conversations"));
    conversationId = JsonPath.read(body(), "$.id");
  }

  @Given("une conversation inexistante")
  public void unknownConversation() {
    conversationId = UUID.randomUUID().toString();
  }

  @Given("un sujet absent de la documentation")
  public void unknownTopic() {
    when(embeddingModel.embed(anyString())).thenReturn(ScenarioContext.axis(1));
  }

  @Given("un quota IA épuisé")
  public void quotaExceeded() {
    when(generator.generate(anyString(), anyList(), anyList()))
        .thenThrow(new AiQuotaExceededException(null));
  }

  @When("je demande {string}")
  public void ask(String question) throws Exception {
    perform(
        post("/api/conversations/{id}/messages", conversationId)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"content\":\"%s\"}".formatted(question)));
  }

  @When("je demande une question de {int} caractères")
  public void askLongQuestion(int length) throws Exception {
    ask("a".repeat(length));
  }

  @When("je relis la conversation")
  public void readConversation() throws Exception {
    perform(get("/api/conversations/{id}", conversationId));
  }

  @When("je supprime la conversation")
  public void deleteConversation() throws Exception {
    perform(delete("/api/conversations/{id}", conversationId));
  }

  @Then("le statut est {int}")
  public void statusIs(int status) {
    assertThat(response.getStatus()).isEqualTo(status);
  }

  @Then("la réponse contient {string}")
  public void answerContains(String text) throws Exception {
    String content = JsonPath.read(body(), "$.content");
    assertThat(content).contains(text);
  }

  @Then("la réponse cite la section {string}")
  public void answerCites(String section) throws Exception {
    List<String> sections = JsonPath.read(body(), "$.sources[*].section");
    assertThat(sections).contains(section);
  }

  @Then("aucune réponse n'est générée")
  public void nothingGenerated() {
    verifyNoInteractions(generator);
  }

  @Then("l'historique transmis contient {string}")
  @SuppressWarnings("unchecked")
  public void historyContains(String text) {
    ArgumentCaptor<List<Message>> history = ArgumentCaptor.forClass(List.class);
    verify(generator, times(2)).generate(anyString(), anyList(), history.capture());
    assertThat(history.getValue())
        .extracting(Message::getContent)
        .anyMatch(content -> content.contains(text));
  }

  @Then("la conversation contient {int} messages")
  public void messageCount(int count) throws Exception {
    List<Object> found = JsonPath.read(body(), "$.messages");
    assertThat(found).hasSize(count);
  }

  @Then("aucun message n'est enregistré")
  public void noMessageSaved() {
    assertThat(messages.count()).isZero();
  }

  private void perform(RequestBuilder request) throws Exception {
    response = mvc.perform(request).andReturn().getResponse();
  }

  private String body() throws Exception {
    return response.getContentAsString(StandardCharsets.UTF_8);
  }
}
