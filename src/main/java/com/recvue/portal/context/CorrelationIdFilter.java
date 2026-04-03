package com.recvue.portal.context;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Reads or generates X-Correlation-ID for each request, puts it in MDC for logging and propagation,
 * and adds it to the response so downstream callers can correlate requests. Clears MDC in {@code
 * finally} to avoid leaking context into pooled threads.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class CorrelationIdFilter extends OncePerRequestFilter {

  public static final String HEADER_CORRELATION_ID = "X-Correlation-ID";
  public static final String MDC_CORRELATION_ID = "correlationId";

  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain)
      throws ServletException, IOException {
    String correlationId = request.getHeader(HEADER_CORRELATION_ID);
    if (correlationId == null || correlationId.isBlank()) {
      correlationId = UUID.randomUUID().toString();
    } else {
      correlationId = correlationId.strip();
    }
    try {
      MDC.put(MDC_CORRELATION_ID, correlationId);
      response.setHeader(HEADER_CORRELATION_ID, correlationId);
      filterChain.doFilter(request, response);
    } finally {
      MDC.remove(MDC_CORRELATION_ID);
    }
  }
}
