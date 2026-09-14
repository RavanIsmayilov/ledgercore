package com.ravan.ledgercore.transaction.repository;

import com.ravan.ledgercore.transaction.model.JournalTransaction;
import com.ravan.ledgercore.transaction.model.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JournalTransactionRepository extends JpaRepository<JournalTransaction, UUID> {

    Optional<JournalTransaction> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<JournalTransaction> findByTenantIdAndReference(UUID tenantId, String reference);

    boolean existsByTenantIdAndReference(UUID tenantId, String reference);

    @Query("""
            select t from JournalTransaction t where t.tenantId = :tenantId
            and (:status is null or t.status = :status)
            and (:accountId is null or exists (
                select 1 from JournalEntry e where e.transactionId = t.id and e.accountId = :accountId))
            and (:reference is null or t.reference = :reference)
            and (:from is null or t.effectiveAt >= :from)
            and (:to is null or t.effectiveAt <= :to)
            order by t.effectiveAt desc
            """)
    Page<JournalTransaction> search(@Param("tenantId") UUID tenantId,
                                     @Param("status") TransactionStatus status,
                                     @Param("accountId") UUID accountId,
                                     @Param("reference") String reference,
                                     @Param("from") Instant from,
                                     @Param("to") Instant to,
                                     Pageable pageable);

    interface DailyVolumeRow {
        Instant getDay();

        long getCount();
    }

    @Query(value = """
            select date_trunc('day', effective_at) as day, count(*) as count
            from journal_transactions
            where tenant_id = :tenantId and status = 'POSTED'
                and effective_at >= :from and effective_at <= :to
            group by day
            order by day
            """, nativeQuery = true)
    List<DailyVolumeRow> dailyVolume(@Param("tenantId") UUID tenantId, @Param("from") Instant from, @Param("to") Instant to);
}
