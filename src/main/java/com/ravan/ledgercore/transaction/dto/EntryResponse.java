package com.ravan.ledgercore.transaction.dto;

import com.ravan.ledgercore.ledger.model.Direction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record EntryResponse(
        UUID id,
        UUID accountId,
        Direction direction,
        BigDecimal amount,
        String currency,
        String description,
        Instant createdAt
) {
}
