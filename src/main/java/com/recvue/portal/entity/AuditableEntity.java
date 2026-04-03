package com.recvue.portal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Base class for JPA entities with tenant isolation and audit fields.
 *
 * <p>All entities extending this class are tenant-scoped: the Hibernate {@code tenantFilter} is
 * applied globally so that queries automatically restrict by {@code tenant_id}. Services cannot
 * forget to scope by tenant.
 *
 * <p>Audit fields ({@code createdAt}, {@code updatedAt}, {@code createdBy}) are populated by Spring
 * Data JPA auditing via {@link AuditingEntityListener}. Ensure {@code @EnableJpaAuditing} and an
 * {@code AuditorAware} bean are configured.
 */
@MappedSuperclass
@EntityListeners({AuditingEntityListener.class, TenantContextEntityListener.class})
@FilterDef(
    name = "tenantFilter",
    defaultCondition = "tenant_id = :tenantId",
    parameters = @ParamDef(name = "tenantId", type = String.class))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@Getter
@Setter
public abstract class AuditableEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @LastModifiedDate
  @Column(nullable = false)
  private Instant updatedAt;

  @CreatedBy
  @Column(updatable = false)
  private String createdBy;

  @Column private String tenantId;

  @Column private String entityId;

  @Column private String entityType;
}
