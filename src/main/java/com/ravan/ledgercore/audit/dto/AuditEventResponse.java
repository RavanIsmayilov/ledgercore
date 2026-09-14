package com.ravan.ledgercore.audit.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record AuditEventResponse(
        UUID id,
        UUID tenantId,
        UUID actorId,
        String action,
        String entityType,
        UUID entityId,
        String correlationId,
        Map<String, Object> metadata,
        Instant createdAt
) {
}
