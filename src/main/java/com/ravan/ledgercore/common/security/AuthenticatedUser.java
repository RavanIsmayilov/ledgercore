package com.ravan.ledgercore.common.security;

import java.util.UUID;

public record AuthenticatedUser(UUID userId, String email) {
}
