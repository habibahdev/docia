package com.habibahdev.docsia.cucumber;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

@CucumberContextConfiguration
@SpringBootTest(
    properties = {
      "spring.ai.google.genai.api-key=test",
      "spring.ai.google.genai.embedding.api-key=test",
      "docsia.ingestion.pause=15s"
    })
@AutoConfigureMockMvc
@Import(TestBeans.class)
public class CucumberSpringConfigTest {}
