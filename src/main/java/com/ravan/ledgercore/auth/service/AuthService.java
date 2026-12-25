package com.ravan.ledgercore.auth.service;

import com.ravan.ledgercore.audit.service.AuditService;
import com.ravan.ledgercore.auth.dto.TokenPairResponse;
import com.ravan.ledgercore.auth.model.RefreshToken;
import com.ravan.ledgercore.auth.repository.RefreshTokenRepository;
import com.ravan.ledgercore.common.exception.ApiException;
import com.ravan.ledgercore.common.exception.ConflictException;
import com.ravan.ledgercore.common.security.JwtProperties;
import com.ravan.ledgercore.common.security.JwtService;
import com.ravan.ledgercore.identity.model.User;
import com.ravan.ledgercore.identity.model.UserStatus;
import com.ravan.ledgercore.identity.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                        PasswordEncoder passwordEncoder, JwtService jwtService, JwtProperties jwtProperties,
                        AuditService auditService) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.auditService = auditService;
    }

    public User register(String email, String rawPassword, String fullName) {
        String normalizedEmail = email.toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("EMAIL_TAKEN", "An account with this email already exists");
        }
        User user = new User(normalizedEmail, passwordEncoder.encode(rawPassword), fullName);
        user = userRepository.save(user);
        auditService.record(null, user.getId(), "USER_REGISTERED", "USER", user.getId(), Map.of());
        return user;
    }

    public TokenPairResponse login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", "Account is disabled");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return issueTokenPair(user);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public TokenPairResponse refresh(String rawRefreshToken) {
        Claims claims;
        try {
            claims = jwtService.parseRefreshToken(rawRefreshToken);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Invalid refresh token");
        }
        UUID tokenId = UUID.fromString(claims.getId());
        String hash = hash(rawRefreshToken);

        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash).orElse(null);
        if (stored == null || !stored.getId().equals(tokenId)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Refresh token not recognized");
        }
        if (stored.getRevokedAt() != null) {
            log.warn("Refresh token reuse detected for user {}", stored.getUserId());
            refreshTokenRepository.revokeAllForUser(stored.getUserId(), Instant.now());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_REUSE", "Refresh token reuse detected, all sessions revoked");
        }
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_EXPIRED", "Refresh token expired");
        }

        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "User not found"));

        TokenPairResponse newPair = issueTokenPair(user);
        UUID newTokenId = UUID.fromString(jwtService.parseRefreshToken(newPair.refreshToken()).getId());
        stored.setRevokedAt(Instant.now());
        stored.setReplacedByTokenId(newTokenId);
        return newPair;
    }

    public void logout(String rawRefreshToken) {
        try {
            Claims claims = jwtService.parseRefreshToken(rawRefreshToken);
            String hash = hash(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
                if (token.getId().equals(UUID.fromString(claims.getId())) && token.getRevokedAt() == null) {
                    token.setRevokedAt(Instant.now());
                }
            });
        } catch (JwtException | IllegalArgumentException ex) {
        }
    }

    private TokenPairResponse issueTokenPair(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        JwtService.IssuedRefreshToken refresh = jwtService.generateRefreshToken(user.getId());
        RefreshToken entity = new RefreshToken(refresh.jti(), user.getId(), hash(refresh.token()), refresh.expiresAt());
        refreshTokenRepository.save(entity);
        return new TokenPairResponse(accessToken, refresh.token(), jwtProperties.getAccessTtlSeconds());
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
