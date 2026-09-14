package com.ravan.ledgercore.transaction.model;

import com.ravan.ledgercore.common.domain.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "journal_transactions", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "reference"}))
@Getter
@Setter
@NoArgsConstructor
public class JournalTransaction extends Auditable {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 24)
    private String reference;

    @Column(name = "external_reference")
    private String externalReference;

    @Column(name = "idempotency_key", length = 200)
    private String idempotencyKey;

    @Column(length = 240)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status = TransactionStatus.PENDING;

    @Column(name = "effective_at", nullable = false)
    private Instant effectiveAt;

    @Column(name = "posted_at")
    private Instant postedAt;

    @Version
    private long version;

    public JournalTransaction(UUID tenantId, String reference, String externalReference, String idempotencyKey,
                               String description, Instant effectiveAt) {
        this.tenantId = tenantId;
        this.reference = reference;
        this.externalReference = externalReference;
        this.idempotencyKey = idempotencyKey;
        this.description = description;
        this.effectiveAt = effectiveAt;
    }
}
