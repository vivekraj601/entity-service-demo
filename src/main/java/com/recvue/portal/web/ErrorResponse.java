package com.recvue.portal.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

/**
 * Unified error envelope returned by {@link GlobalExceptionHandler}. Exposed to clients only; never
 * includes stack traces, exception class names, or cause chains.
 *
 * <p>Fields are intentionally limited to: status, code, message, traceId, timestamp (and optional
 * path, errors). This ensures no stack trace or internal details leak into the response.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(
    int status,
    String code,
    String message,
    String traceId,
    Instant timestamp,
    String path,
    List<FieldErrorDetail> errors) {

  /** Single field validation error (e.g. from {@code @Valid}). */
  public record FieldErrorDetail(String field, String message) {}
}
