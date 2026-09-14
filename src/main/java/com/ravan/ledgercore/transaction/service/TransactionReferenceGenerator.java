package com.ravan.ledgercore.transaction.service;

import com.ravan.ledgercore.transaction.repository.JournalTransactionRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.UUID;

@Component
public class TransactionReferenceGenerator {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int LENGTH = 14;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JournalTransactionRepository transactionRepository;

    public TransactionReferenceGenerator(JournalTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public String generate(UUID tenantId) {
        for (int attempt = 0; attempt < 20; attempt++) {
            String candidate = "TX-" + randomSuffix();
            if (!transactionRepository.existsByTenantIdAndReference(tenantId, candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to generate a unique transaction reference after multiple attempts");
    }

    private String randomSuffix() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
