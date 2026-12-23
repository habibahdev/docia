package com.habibahdev.docsia.ai.exception;

public class AiUnavailableException extends RuntimeException {
  public AiUnavailableException(Throwable cause) {
    super("Le service IA est indisponible.", cause);
  }
}
