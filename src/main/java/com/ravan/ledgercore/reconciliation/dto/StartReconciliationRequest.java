package com.ravan.ledgercore.reconciliation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record StartReconciliationRequest(
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd
) {
}
