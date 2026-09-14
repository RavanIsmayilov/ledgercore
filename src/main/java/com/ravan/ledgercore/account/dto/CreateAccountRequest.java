package com.ravan.ledgercore.account.dto;

import com.ravan.ledgercore.account.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull AccountType type,
        @NotBlank @Size(min = 3, max = 3) String currency
) {
}
