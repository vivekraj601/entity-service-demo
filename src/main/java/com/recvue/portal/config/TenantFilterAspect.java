package com.recvue.portal.config;

import com.recvue.portal.context.TenantContextHolder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Enables the Hibernate {@code tenantFilter} at the start of each transactional method so that all
 * queries are automatically scoped by the current request's tenant. The filter is applied globally
 * so that no service can forget to restrict by tenant.
 *
 * <p>When there is no tenant in {@link TenantContextHolder}, the filter is not enabled (no
 * tenant_id restriction). Align with RLS and {@link
 * com.recvue.portal.context.TenantAwareDataSource} for "no tenant" semantics.
 */
@Aspect
@Component
@Profile("!test")
@Order(Ordered.LOWEST_PRECEDENCE + 100)
public class TenantFilterAspect {

  @PersistenceContext private EntityManager entityManager;

  @Before("@annotation(org.springframework.transaction.annotation.Transactional)")
  public void enableTenantFilter(JoinPoint joinPoint) {
    var context = TenantContextHolder.get();
    if (!context.hasTenant()) {
      return;
    }
    Session session = entityManager.unwrap(Session.class);
    session
        .enableFilter(TenantFilterAspect.TENANT_FILTER_NAME)
        .setParameter("tenantId", context.tenantId());
  }

  /** Must match the name in {@link com.recvue.portal.entity.AuditableEntity} {@code @FilterDef}. */
  public static final String TENANT_FILTER_NAME = "tenantFilter";
}
