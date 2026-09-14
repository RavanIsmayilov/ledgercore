package com.ravan.ledgercore.reconciliation.repository;

import com.ravan.ledgercore.reconciliation.model.ReconciliationRun;
import com.ravan.ledgercore.reconciliation.model.ReconciliationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ReconciliationRunRepository extends JpaRepository<ReconciliationRun, UUID> {

    Optional<ReconciliationRun> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsByTenantIdAndStatus(UUID tenantId, ReconciliationStatus status);

    Page<ReconciliationRun> findByTenantId(UUID tenantId, Pageable pageable);
}
