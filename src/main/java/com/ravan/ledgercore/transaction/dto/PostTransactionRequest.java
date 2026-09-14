package com.ravan.ledgercore.transaction.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record PostTransactionRequest(
        @NotBlank @Size(max = 240) String description,
        String externalReference,
        Instant effectiveAt,
        @NotEmpty @Valid List<EntryLineRequest> entries
) {
}
