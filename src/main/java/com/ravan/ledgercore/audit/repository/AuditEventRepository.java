package com.ravan.ledgercore.audit.repository;

import com.ravan.ledgercore.audit.model.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {

    Page<AuditEvent> findByTenantIdAndCreatedAtBetween(UUID tenantId, Instant from, Instant to, Pageable pageable);

    Page<AuditEvent> findByTenantIdAndEntityTypeAndEntityId(UUID tenantId, String entityType, UUID entityId, Pageable pageable);

    Page<AuditEvent> findByTenantId(UUID tenantId, Pageable pageable);
}
