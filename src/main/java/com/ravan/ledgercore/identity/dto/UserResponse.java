package com.ravan.ledgercore.identity.dto;

import com.ravan.ledgercore.identity.model.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String fullName,
        UserStatus status,
        Instant createdAt
) {
}
