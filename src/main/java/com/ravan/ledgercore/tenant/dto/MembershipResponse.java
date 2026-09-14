package com.ravan.ledgercore.tenant.dto;

import com.ravan.ledgercore.common.security.Role;

import java.time.Instant;
import java.util.UUID;

public record MembershipResponse(
        UUID id,
        UUID tenantId,
        UUID userId,
        String userEmail,
        Role role,
        Instant createdAt
) {
}
