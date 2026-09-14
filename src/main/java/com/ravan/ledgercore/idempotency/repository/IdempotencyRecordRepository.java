package com.ravan.ledgercore.idempotency.repository;

import com.ravan.ledgercore.idempotency.model.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, UUID> {
    Optional<IdempotencyRecord> findByTenantIdAndOperationAndIdempotencyKey(
            UUID tenantId, String operation, String idempotencyKey);
}
