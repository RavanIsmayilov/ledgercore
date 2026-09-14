package com.ravan.ledgercore.account.service;

import com.ravan.ledgercore.account.repository.AccountRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.UUID;

@Component
public class AccountCodeGenerator {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int LENGTH = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;

    public AccountCodeGenerator(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public String generate(UUID tenantId) {
        for (int attempt = 0; attempt < 20; attempt++) {
            String candidate = "AC-" + randomSuffix();
            if (!accountRepository.existsByTenantIdAndCode(tenantId, candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to generate a unique account code after multiple attempts");
    }

    private String randomSuffix() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
