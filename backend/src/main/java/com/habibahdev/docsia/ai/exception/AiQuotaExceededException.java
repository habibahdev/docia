package com.habibahdev.docsia.ai.exception;

public class AiQuotaExceededException extends RuntimeException {
  public AiQuotaExceededException(Throwable cause) {
    super("Quota IA atteint, réessayez plus tard.", cause);
  }
}
