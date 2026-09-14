package com.ravan.ledgercore.account.model;

import com.ravan.ledgercore.common.domain.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ledger_accounts", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
@Getter
@Setter
@NoArgsConstructor
public class LedgerAccount extends Auditable {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountType type;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(name = "current_debit", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentDebit = BigDecimal.ZERO;

    @Column(name = "current_credit", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentCredit = BigDecimal.ZERO;

    @Version
    private long version;

    public LedgerAccount(UUID tenantId, String code, String name, AccountType type, String currency) {
        this.tenantId = tenantId;
        this.code = code;
        this.name = name;
        this.type = type;
        this.currency = currency;
    }

    public boolean acceptsPostings() {
        return status == AccountStatus.ACTIVE;
    }
}
