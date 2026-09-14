package com.ravan.ledgercore.tenant.dto;

import com.ravan.ledgercore.tenant.model.TenantStatus;

import java.time.Instant;
import java.util.UUID;

public record TenantResponse(
        UUID id,
        String name,
        String slug,
        String baseCurrency,
        TenantStatus status,
        Instant createdAt
) {
}
