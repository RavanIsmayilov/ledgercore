package com.ravan.ledgercore.auth.dto;

public record TokenPairResponse(
        String accessToken,
        String refreshToken,
        long expiresInSeconds
) {
}
