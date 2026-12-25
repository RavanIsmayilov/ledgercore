package com.ravan.ledgercore.transaction.repository;

import com.ravan.ledgercore.transaction.model.JournalTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JournalTransactionRepository extends JpaRepository<JournalTransaction, UUID>,
        JpaSpecificationExecutor<JournalTransaction> {

    Optional<JournalTransaction> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<JournalTransaction> findByTenantIdAndReference(UUID tenantId, String reference);

    boolean existsByTenantIdAndReference(UUID tenantId, String reference);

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
