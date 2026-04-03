package com.recvue.portal.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * CORS configuration bound from {@code app.cors.*}. Override per environment in {@code
 * application-{env}.yml} (e.g. {@code application-prod.yml}) or via environment variables (e.g.
 * {@code APP_CORS_ALLOWED_ORIGINS} for comma-separated origins when using relaxed binding).
 */
@ConfigurationProperties(prefix = "app.cors")
@Validated
public class CorsProperties {

  /**
   * Allowed origins (e.g. https://app.example.com). Use {@code *} to allow any origin (not
   * recommended with credentials).
   */
  private List<String> allowedOrigins = List.of("http://localhost:3000", "http://localhost:8080");

  /** Allowed HTTP methods. */
  private List<String> allowedMethods = List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");

  /** Allowed request headers. Use {@code *} to allow all. */
  private List<String> allowedHeaders = List.of("*");

  /** Whether to send credentials (cookies, Authorization header) in cross-origin requests. */
  private boolean allowCredentials = true;

  /** Max age in seconds for preflight response caching. */
  private long maxAge = 3600;

  public List<String> getAllowedOrigins() {
    return allowedOrigins;
  }

  public void setAllowedOrigins(List<String> allowedOrigins) {
    this.allowedOrigins = allowedOrigins != null ? allowedOrigins : List.of();
  }

  public List<String> getAllowedMethods() {
    return allowedMethods;
  }

  public void setAllowedMethods(List<String> allowedMethods) {
    this.allowedMethods = allowedMethods != null ? allowedMethods : List.of();
  }

  public List<String> getAllowedHeaders() {
    return allowedHeaders;
  }

  public void setAllowedHeaders(List<String> allowedHeaders) {
    this.allowedHeaders = allowedHeaders != null ? allowedHeaders : List.of();
  }

  public boolean isAllowCredentials() {
    return allowCredentials;
  }

  public void setAllowCredentials(boolean allowCredentials) {
    this.allowCredentials = allowCredentials;
  }

  public long getMaxAge() {
    return maxAge;
  }

  public void setMaxAge(long maxAge) {
    this.maxAge = maxAge;
  }
}
