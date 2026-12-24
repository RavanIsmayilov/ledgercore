package com.ravan.ledgercore.reconciliation.dto;

import com.ravan.ledgercore.reconciliation.model.ReconciliationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ReconciliationRunResponse(
        UUID id,
        UUID tenantId,
        LocalDate periodStart,
        LocalDate periodEnd,
        ReconciliationStatus status,
        BigDecimal expectedTotal,
        BigDecimal actualTotal,
        BigDecimal difference,
        int accountsChecked,
        int discrepancyCount,
        Instant startedAt,
        Instant completedAt
) {
}
