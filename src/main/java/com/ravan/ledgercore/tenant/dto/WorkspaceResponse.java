package com.ravan.ledgercore.tenant.dto;

import com.ravan.ledgercore.common.security.Role;

import java.util.UUID;

public record WorkspaceResponse(
        UUID id,
        String name,
        String slug,
        String baseCurrency,
        Role role
) {
}
