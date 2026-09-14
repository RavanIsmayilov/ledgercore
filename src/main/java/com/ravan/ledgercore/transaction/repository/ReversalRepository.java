package com.ravan.ledgercore.transaction.repository;

import com.ravan.ledgercore.transaction.model.Reversal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ReversalRepository extends JpaRepository<Reversal, UUID> {
    Optional<Reversal> findByOriginalTransactionId(UUID originalTransactionId);

    boolean existsByOriginalTransactionId(UUID originalTransactionId);
}
