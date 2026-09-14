package com.ravan.ledgercore.reporting.dto;

import com.ravan.ledgercore.account.model.AccountType;

import java.math.BigDecimal;
import java.util.UUID;

public record TrialBalanceRow(
        UUID accountId,
        String code,
        String name,
        AccountType type,
        String currency,
        BigDecimal debit,
        BigDecimal credit,
        BigDecimal netBalance
) {
}
