package com.ravan.ledgercore.account.dto;

import com.ravan.ledgercore.account.model.AccountStatus;
import com.ravan.ledgercore.account.model.AccountType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        UUID tenantId,
        String code,
        String name,
        AccountType type,
        String currency,
        AccountStatus status,
        BigDecimal currentDebit,
        BigDecimal currentCredit,
        long version,
        Instant createdAt
) {
}
