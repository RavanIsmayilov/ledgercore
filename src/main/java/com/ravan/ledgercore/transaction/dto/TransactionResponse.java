package com.ravan.ledgercore.transaction.dto;

import com.ravan.ledgercore.transaction.model.TransactionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID tenantId,
        String reference,
        String externalReference,
        String idempotencyKey,
        String description,
        TransactionStatus status,
        Instant effectiveAt,
        Instant postedAt,
        long version,
        Instant createdAt,
        List<EntryResponse> entries
) {
}
