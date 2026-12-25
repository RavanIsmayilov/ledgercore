package com.ravan.ledgercore.transaction.repository;

import com.ravan.ledgercore.ledger.model.JournalEntry;
import com.ravan.ledgercore.transaction.model.JournalTransaction;
import com.ravan.ledgercore.transaction.model.TransactionStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

public record TransactionFilter(TransactionStatus status, UUID accountId, String text, Instant from, Instant to) {

    private static final char ESCAPE = '\\';

    public static TransactionFilter ofStatus(TransactionStatus status) {
        return new TransactionFilter(status, null, null, null, null);
    }

    public Specification<JournalTransaction> within(UUID tenantId) {
        return Specification.allOf(Stream.of(ownedBy(tenantId), hasStatus(), touchesAccount(), matchesText(),
                startsAt(), endsAt()).filter(Objects::nonNull).toList());
    }

    private static Specification<JournalTransaction> ownedBy(UUID tenantId) {
        return (transaction, query, builder) -> builder.equal(transaction.get("tenantId"), tenantId);
    }

    private Specification<JournalTransaction> hasStatus() {
        return status == null ? null
                : (transaction, query, builder) -> builder.equal(transaction.get("status"), status);
    }

    private Specification<JournalTransaction> touchesAccount() {
        return accountId == null ? null : (transaction, query, builder) -> {
            var entries = query.subquery(UUID.class);
            var entry = entries.from(JournalEntry.class);
            entries.select(entry.get("transactionId")).where(builder.equal(entry.get("accountId"), accountId));
            return transaction.get("id").in(entries);
        };
    }

    private Specification<JournalTransaction> matchesText() {
        return text == null || text.isBlank() ? null : (transaction, query, builder) -> {
            String pattern = "%" + escaped(text.trim().toLowerCase()) + "%";
            return builder.or(
                    builder.like(builder.lower(transaction.get("reference")), pattern, ESCAPE),
                    builder.like(builder.lower(transaction.get("description")), pattern, ESCAPE),
                    builder.like(builder.lower(transaction.get("externalReference")), pattern, ESCAPE));
        };
    }

    private Specification<JournalTransaction> startsAt() {
        return from == null ? null
                : (transaction, query, builder) -> builder.greaterThanOrEqualTo(transaction.get("effectiveAt"), from);
    }

    private Specification<JournalTransaction> endsAt() {
        return to == null ? null
                : (transaction, query, builder) -> builder.lessThanOrEqualTo(transaction.get("effectiveAt"), to);
    }

    private static String escaped(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
