package com.ravan.ledgercore.tenant.dto;

import com.ravan.ledgercore.common.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteMemberRequest(
        @NotBlank @Email String email,
        @NotNull Role role
) {
}
