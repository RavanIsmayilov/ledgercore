package com.ravan.ledgercore.reconciliation.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DiscrepancyResponse(
        UUID id,
        UUID accountId,
        BigDecimal expectedDebit,
        BigDecimal expectedCredit,
        BigDecimal actualDebit,
        BigDecimal actualCredit,
        BigDecimal difference,
        Instant createdAt
) {
}
