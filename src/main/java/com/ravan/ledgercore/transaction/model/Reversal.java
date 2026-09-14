package com.ravan.ledgercore.transaction.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reversals", uniqueConstraints = @UniqueConstraint(columnNames = {"original_transaction_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Reversal {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "original_transaction_id", nullable = false)
    private UUID originalTransactionId;

    @Column(name = "reversal_transaction_id", nullable = false)
    private UUID reversalTransactionId;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "actor_id", nullable = false)
    private UUID actorId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Reversal(UUID originalTransactionId, UUID reversalTransactionId, String reason, UUID actorId) {
        this.originalTransactionId = originalTransactionId;
        this.reversalTransactionId = reversalTransactionId;
        this.reason = reason;
        this.actorId = actorId;
    }
}
