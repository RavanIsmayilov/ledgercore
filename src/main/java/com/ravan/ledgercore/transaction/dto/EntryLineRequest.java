package com.ravan.ledgercore.transaction.dto;

import com.ravan.ledgercore.ledger.model.Direction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record EntryLineRequest(
        @NotNull UUID accountId,
        @NotNull Direction direction,
        @NotNull @DecimalMin(value = "0.0001") BigDecimal amount,
        @NotNull @Size(min = 3, max = 3) String currency,
        String description
) {
}
