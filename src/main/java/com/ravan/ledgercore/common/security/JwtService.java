package com.ravan.ledgercore.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey accessKey;
    private final SecretKey refreshKey;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.accessKey = Keys.hmacShaKeyFor(properties.getAccessSecret().getBytes(StandardCharsets.UTF_8));
        this.refreshKey = Keys.hmacShaKeyFor(properties.getRefreshSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(UUID userId, String email) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("type", TokenType.ACCESS.name())
                .issuer(properties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(properties.getAccessTtlSeconds())))
                .signWith(accessKey)
                .compact();
    }

    public IssuedRefreshToken generateRefreshToken(UUID userId) {
        Instant now = Instant.now();
        UUID jti = UUID.randomUUID();
        Instant expiresAt = now.plusSeconds(properties.getRefreshTtlSeconds());
        String token = Jwts.builder()
                .id(jti.toString())
                .subject(userId.toString())
                .claim("type", TokenType.REFRESH.name())
                .issuer(properties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(refreshKey)
                .compact();
        return new IssuedRefreshToken(token, jti, expiresAt);
    }

    public Claims parseAccessToken(String token) {
        return parse(token, accessKey, TokenType.ACCESS);
    }

    public Claims parseRefreshToken(String token) {
        return parse(token, refreshKey, TokenType.REFRESH);
    }

    private Claims parse(String token, SecretKey key, TokenType expectedType) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        String type = claims.get("type", String.class);
        if (!expectedType.name().equals(type)) {
            throw new JwtException("Unexpected token type: " + type);
        }
        return claims;
    }

    public record IssuedRefreshToken(String token, UUID jti, Instant expiresAt) {
    }
}
