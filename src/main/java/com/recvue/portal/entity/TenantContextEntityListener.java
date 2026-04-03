package com.recvue.portal.entity;

import com.recvue.portal.context.TenantContextHolder;
import jakarta.persistence.PrePersist;

/**
 * JPA callback that sets {@code tenantId}, {@code entityId}, and {@code entityType} on {@link
 * AuditableEntity} from the current {@link com.recvue.portal.context.TenantContextHolder} when the
 * entity is persisted. Ensures all auditable entities are consistently tagged with request context.
 */
public final class TenantContextEntityListener {

  private TenantContextEntityListener() {}

  @PrePersist
  public void setTenantContext(AuditableEntity entity) {
    var context = TenantContextHolder.get();
    if (context.hasTenant()) {
      entity.setTenantId(context.tenantId());
      entity.setEntityId(context.entityId() != null ? context.entityId() : "");
      entity.setEntityType(context.entityType() != null ? context.entityType() : "");
    }
  }
}
