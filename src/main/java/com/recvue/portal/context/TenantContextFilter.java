package com.recvue.portal.context;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Populates {@link TenantContextHolder} from X-Tenant-ID, X-Entity-ID, and X-Entity-Type headers on
 * every request. Also puts tenantId, entityId, and entityType into MDC so they appear in structured
 * logs (e.g. traceId, spanId, tenantId, correlationId). Clears the holder and MDC in {@code
 * finally} to avoid leaking context into pooled threads.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 100)
public class TenantContextFilter extends OncePerRequestFilter {

  public static final String HEADER_TENANT_ID = "X-Tenant-ID";
  public static final String HEADER_ENTITY_ID = "X-Entity-ID";
  public static final String HEADER_ENTITY_TYPE = "X-Entity-Type";

  /** MDC keys for structured logging; must match logback-spring.xml. */
  public static final String MDC_TENANT_ID = "tenantId";

  public static final String MDC_ENTITY_ID = "entityId";
  public static final String MDC_ENTITY_TYPE = "entityType";

  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain)
      throws ServletException, IOException {
    try {
      String tenantId = blankToNull(request.getHeader(HEADER_TENANT_ID));
      String entityId = blankToNull(request.getHeader(HEADER_ENTITY_ID));
      String entityType = blankToNull(request.getHeader(HEADER_ENTITY_TYPE));

      TenantContextHolder.set(new TenantContext(tenantId, entityId, entityType));

      MDC.put(MDC_TENANT_ID, tenantId != null ? tenantId : "");
      MDC.put(MDC_ENTITY_ID, entityId != null ? entityId : "");
      MDC.put(MDC_ENTITY_TYPE, entityType != null ? entityType : "");

      filterChain.doFilter(request, response);
    } finally {
      TenantContextHolder.clear();
      MDC.remove(MDC_TENANT_ID);
      MDC.remove(MDC_ENTITY_ID);
      MDC.remove(MDC_ENTITY_TYPE);
    }
  }

  private static String blankToNull(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    return value.strip();
  }
}
