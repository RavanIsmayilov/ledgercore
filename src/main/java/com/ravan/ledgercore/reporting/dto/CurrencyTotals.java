package com.ravan.ledgercore.reporting.dto;

import java.math.BigDecimal;

public record CurrencyTotals(
        String currency,
        BigDecimal totalDebit,
        BigDecimal totalCredit
) {
}
