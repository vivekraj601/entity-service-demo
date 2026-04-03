package com.recvue.portal.context;

import java.util.Optional;

/**
 * Immutable tenant and entity context for the current request. Populated from X-Tenant-ID,
 * X-Entity-ID, and X-Entity-Type headers.
 */
public record TenantContext(String tenantId, String entityId, String entityType) {

  /** Empty context when no tenant headers are present. */
  public static final TenantContext EMPTY = new TenantContext(null, null, null);

  public Optional<String> getTenantId() {
    return Optional.ofNullable(tenantId);
  }

  public Optional<String> getEntityId() {
    return Optional.ofNullable(entityId);
  }

  public Optional<String> getEntityType() {
    return Optional.ofNullable(entityType);
  }

  public boolean hasTenant() {
    return tenantId != null && !tenantId.isBlank();
  }
}
