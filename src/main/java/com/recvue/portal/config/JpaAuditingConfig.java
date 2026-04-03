package com.recvue.portal.config;

import com.recvue.portal.context.TenantContextHolder;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables Spring Data JPA auditing for {@code @CreatedDate}, {@code @LastModifiedDate}, and
 * {@code @CreatedBy}. The auditor is resolved from the current request's {@link
 * com.recvue.portal.context.TenantContextHolder} (entityId, or tenantId when entityId is absent) so
 * that audit trails are tenant- and entity-scoped.
 */
@Configuration
@EnableJpaAuditing
@Profile("!test")
public class JpaAuditingConfig {

  /**
   * Resolves the current auditor from tenant context: uses {@code entityId} when present (the
   * acting entity within the tenant), otherwise {@code tenantId}. Returns empty when no tenant is
   * set (e.g. batch or system operations).
   */
  @Bean
  public AuditorAware<String> auditorProvider() {
    return () -> {
      var context = TenantContextHolder.get();
      if (!context.hasTenant()) {
        return Optional.empty();
      }
      String auditor =
          context.entityId() != null && !context.entityId().isBlank()
              ? context.entityId()
              : context.tenantId();
      return Optional.of(auditor);
    };
  }
}
