package com.ravan.ledgercore.auth.web;

import com.ravan.ledgercore.auth.dto.LoginRequest;
import com.ravan.ledgercore.auth.dto.RefreshRequest;
import com.ravan.ledgercore.auth.dto.RegisterRequest;
import com.ravan.ledgercore.auth.dto.TokenPairResponse;
import com.ravan.ledgercore.auth.service.AuthService;
import com.ravan.ledgercore.common.exception.ApiException;
import com.ravan.ledgercore.common.web.RateLimiter;
import com.ravan.ledgercore.identity.dto.UserResponse;
import com.ravan.ledgercore.identity.mapper.UserMapper;
import com.ravan.ledgercore.identity.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;
    private final RateLimiter rateLimiter;

    public AuthController(AuthService authService, UserMapper userMapper, RateLimiter rateLimiter) {
        this.authService = authService;
        this.userMapper = userMapper;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request.email(), request.password(), request.fullName());
        return userMapper.toResponse(user);
    }

    @PostMapping("/login")
    public TokenPairResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        enforceRateLimit("login:" + request.email().toLowerCase());
        return authService.login(request.email(), request.password());
    }

    @PostMapping("/refresh")
    public TokenPairResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
    }

    private void enforceRateLimit(String key) {
        if (!rateLimiter.allow(key, 10, Duration.ofMinutes(1))) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED", "Too many login attempts, try again later");
        }
    }
}
