package com.ravan.ledgercore.reconciliation.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_discrepancies")
@Getter
@Setter
@NoArgsConstructor
public class ReconciliationDiscrepancy {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "reconciliation_run_id", nullable = false)
    private UUID reconciliationRunId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "expected_debit", nullable = false, precision = 19, scale = 4)
    private BigDecimal expectedDebit;

    @Column(name = "expected_credit", nullable = false, precision = 19, scale = 4)
    private BigDecimal expectedCredit;

    @Column(name = "actual_debit", nullable = false, precision = 19, scale = 4)
    private BigDecimal actualDebit;

    @Column(name = "actual_credit", nullable = false, precision = 19, scale = 4)
    private BigDecimal actualCredit;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal difference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public ReconciliationDiscrepancy(UUID reconciliationRunId, UUID accountId, BigDecimal expectedDebit,
                                      BigDecimal expectedCredit, BigDecimal actualDebit, BigDecimal actualCredit) {
        this.reconciliationRunId = reconciliationRunId;
        this.accountId = accountId;
        this.expectedDebit = expectedDebit;
        this.expectedCredit = expectedCredit;
        this.actualDebit = actualDebit;
        this.actualCredit = actualCredit;
        this.difference = expectedDebit.subtract(expectedCredit).subtract(actualDebit.subtract(actualCredit)).abs();
    }
}
