package com.habibahdev.docsia.ai.service;

import com.google.genai.errors.ApiException;
import com.habibahdev.docsia.ai.exception.AiQuotaExceededException;
import com.habibahdev.docsia.ai.exception.AiUnavailableException;
import java.util.function.Supplier;

public final class AiCalls {
  private AiCalls() {}

  public static <T> T execute(Supplier<T> call) {
    try {
      return call.get();
    } catch (RuntimeException e) {
      for (Throwable cause = e; cause != null; cause = cause.getCause()) {
        if (cause instanceof ApiException api && api.code() == 429) {
          throw new AiQuotaExceededException(e);
        }
      }
      throw new AiUnavailableException(e);
    }
  }
}
