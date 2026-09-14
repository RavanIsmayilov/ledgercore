package com.ravan.ledgercore.ledger.service;

import com.ravan.ledgercore.ledger.model.Direction;

import java.math.BigDecimal;
import java.util.UUID;

public record EntryLine(
        UUID accountId,
        Direction direction,
        BigDecimal amount,
        String currency,
        String description
) {
}
