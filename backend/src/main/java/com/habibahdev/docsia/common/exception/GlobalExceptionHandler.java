package com.habibahdev.docsia.common.exception;

import com.habibahdev.docsia.ai.exception.AiQuotaExceededException;
import com.habibahdev.docsia.ai.exception.AiUnavailableException;
import com.habibahdev.docsia.conversation.exception.ConversationNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(ConversationNotFoundException.class)
  ProblemDetail notFound(ConversationNotFoundException e) {
    return problem(HttpStatus.NOT_FOUND, e);
  }

  @ExceptionHandler(AiQuotaExceededException.class)
  ProblemDetail quotaExceeded(AiQuotaExceededException e) {
    return problem(HttpStatus.TOO_MANY_REQUESTS, e);
  }

  @ExceptionHandler(AiUnavailableException.class)
  ProblemDetail unavailable(AiUnavailableException e) {
    LOGGER.error("AI call failed", e);
    return problem(HttpStatus.SERVICE_UNAVAILABLE, e);
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String detail = e.getBindingResult().getFieldErrors().getFirst().getDefaultMessage();
    return ResponseEntity.badRequest()
        .body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail));
  }

  private ProblemDetail problem(HttpStatus status, RuntimeException e) {
    return ProblemDetail.forStatusAndDetail(status, e.getMessage());
  }
}
