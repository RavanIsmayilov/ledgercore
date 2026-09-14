package com.ravan.ledgercore.account.repository;

import com.ravan.ledgercore.account.model.LedgerAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<LedgerAccount, UUID> {

    Optional<LedgerAccount> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsByTenantIdAndCode(UUID tenantId, String code);

    Page<LedgerAccount> findByTenantId(UUID tenantId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from LedgerAccount a where a.id in :ids order by a.id asc")
    List<LedgerAccount> lockAllByIdInOrderById(@Param("ids") List<UUID> ids);

    interface CurrencyTotalsRow {
        String getCurrency();

        BigDecimal getTotalDebit();

        BigDecimal getTotalCredit();
    }

    @Query("""
            select a.currency as currency, coalesce(sum(a.currentDebit), 0) as totalDebit,
                   coalesce(sum(a.currentCredit), 0) as totalCredit
            from LedgerAccount a where a.tenantId = :tenantId
            group by a.currency
            """)
    List<CurrencyTotalsRow> totalsByCurrency(@Param("tenantId") UUID tenantId);
}
