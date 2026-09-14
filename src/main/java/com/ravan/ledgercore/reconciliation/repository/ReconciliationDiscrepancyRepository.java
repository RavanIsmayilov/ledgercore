package com.ravan.ledgercore.reconciliation.repository;

import com.ravan.ledgercore.reconciliation.model.ReconciliationDiscrepancy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReconciliationDiscrepancyRepository extends JpaRepository<ReconciliationDiscrepancy, UUID> {
    Page<ReconciliationDiscrepancy> findByReconciliationRunId(UUID reconciliationRunId, Pageable pageable);
}
