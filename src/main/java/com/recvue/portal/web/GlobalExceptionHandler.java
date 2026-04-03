package com.recvue.portal.web;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Global exception handler that returns a unified error envelope and never exposes stack traces,
 * exception class names, or cause chains to the client. All such details are logged server-side
 * only.
 *
 * <p>Response shape: {@code { status, code, message, traceId, timestamp [, path] [, errors] }}. No
 * {@code stackTrace}, {@code exception}, or {@code cause} fields are ever included.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  private static final String GENERIC_ERROR_MESSAGE = "An unexpected error occurred";
  private static final String TRACE_ID_MDC_KEY = "traceId";

  /**
   * Bean Validation failures ({@code @Valid}) on request body. Returns 400 with a summary message
   * and per-field errors. No stack trace or exception class name is included.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    BindingResult result = ex.getBindingResult();
    List<ErrorResponse.FieldErrorDetail> errors =
        result.getFieldErrors().stream()
            .map(
                fe ->
                    new ErrorResponse.FieldErrorDetail(
                        fe.getField(),
                        fe.getDefaultMessage() != null ? fe.getDefaultMessage() : ""))
            .collect(Collectors.toList());
    String message = "Validation failed";
    ErrorResponse body =
        new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "VALIDATION_FAILED",
            message,
            getTraceId(),
            Instant.now(),
            request.getRequestURI(),
            errors);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  /**
   * Access denied (e.g. {@code @PreAuthorize} denied). Returns 403 with a generic message. Full
   * exception is logged at debug to avoid leaking details to the client.
   */
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDenied(
      AccessDeniedException ex, HttpServletRequest request) {
    log.debug("Access denied: {}", ex.getMessage());
    ErrorResponse body =
        new ErrorResponse(
            HttpStatus.FORBIDDEN.value(),
            "FORBIDDEN",
            "Access denied",
            getTraceId(),
            Instant.now(),
            request.getRequestURI(),
            null);
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
  }

  /**
   * Authentication failures (e.g. invalid or expired JWT). Returns 401 with a generic message. No
   * JWT or exception details are included in the response.
   */
  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ErrorResponse> handleAuthentication(
      AuthenticationException ex, HttpServletRequest request) {
    log.debug("Authentication failed: {}", ex.getMessage());
    ErrorResponse body =
        new ErrorResponse(
            HttpStatus.UNAUTHORIZED.value(),
            "UNAUTHORIZED",
            "Unauthorized",
            getTraceId(),
            Instant.now(),
            request.getRequestURI(),
            null);
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
  }

  /**
   * 404 when no handler is found for the path. Returns a sanitized 404 response without stack
   * trace.
   */
  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ErrorResponse> handleNoResourceFound(
      NoResourceFoundException ex, HttpServletRequest request) {
    ErrorResponse body =
        new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            "NOT_FOUND",
            "Resource not found",
            getTraceId(),
            Instant.now(),
            request.getRequestURI(),
            null);
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }

  /**
   * Catch-all for any unhandled exception. Returns 500 with a fixed generic message; the real
   * exception message and stack trace are never sent to the client. The full exception is logged
   * server-side so support can use {@code traceId} to find the stack trace in logs.
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleException(Exception ex, HttpServletRequest request) {
    log.error("Unexpected error (traceId={}): {}", getTraceId(), ex.getMessage(), ex);
    ErrorResponse body =
        new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "INTERNAL_ERROR",
            GENERIC_ERROR_MESSAGE,
            getTraceId(),
            Instant.now(),
            request.getRequestURI(),
            null);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
  }

  /** Reads trace ID from MDC (e.g. from Micrometer/OpenTelemetry) for correlation with logs. */
  private static String getTraceId() {
    String traceId = MDC.get(TRACE_ID_MDC_KEY);
    return traceId != null ? traceId : "";
  }
}
