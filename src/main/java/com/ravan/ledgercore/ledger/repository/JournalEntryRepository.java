package com.ravan.ledgercore.ledger.repository;

import com.ravan.ledgercore.ledger.model.Direction;
import com.ravan.ledgercore.ledger.model.JournalEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {

    List<JournalEntry> findByTransactionId(UUID transactionId);

    List<JournalEntry> findByTransactionIdIn(Collection<UUID> transactionIds);

    Page<JournalEntry> findByAccountIdOrderByCreatedAtDesc(UUID accountId, Pageable pageable);

    List<JournalEntry> findTop50ByAccountIdAndCreatedAtLessThanOrderByCreatedAtDesc(UUID accountId, Instant cursor);

    List<JournalEntry> findTop50ByAccountIdOrderByCreatedAtDesc(UUID accountId);

    @Query("""
            select coalesce(sum(e.amount), 0) from JournalEntry e
            where e.accountId = :accountId and e.direction = :direction
            """)
    BigDecimal sumByAccountAndDirection(@Param("accountId") UUID accountId, @Param("direction") Direction direction);
}
