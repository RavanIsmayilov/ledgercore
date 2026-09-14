package com.ravan.ledgercore.reporting.dto;

import com.ravan.ledgercore.transaction.dto.EntryResponse;

import java.time.Instant;
import java.util.List;

public record StatementPage(
        List<EntryResponse> entries,
        Instant nextCursor,
        boolean hasMore
) {
}
