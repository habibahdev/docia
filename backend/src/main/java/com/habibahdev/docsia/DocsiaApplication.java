package com.habibahdev.docsia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DocsiaApplication {

  public static void main(String[] args) {
    SpringApplication.run(DocsiaApplication.class, args);
  }
}
