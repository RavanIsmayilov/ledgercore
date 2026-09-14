package com.ravan.ledgercore.ledger.service;

import com.ravan.ledgercore.common.exception.UnprocessableException;
import com.ravan.ledgercore.ledger.model.Direction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class JournalValidator {

    public void validate(List<EntryLine> entries) {
        if (entries == null || entries.size() < 2) {
            throw new UnprocessableException("A journal transaction requires at least two entries");
        }
        Map<String, BigDecimal> debitsByCurrency = new HashMap<>();
        Map<String, BigDecimal> creditsByCurrency = new HashMap<>();

        for (EntryLine entry : entries) {
            if (entry.amount() == null || entry.amount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new UnprocessableException("Entry amounts must be positive: account " + entry.accountId());
            }
            if (entry.currency() == null || entry.currency().length() != 3) {
                throw new UnprocessableException("Entry currency must be a 3-letter ISO code: account " + entry.accountId());
            }
            Map<String, BigDecimal> bucket = entry.direction() == Direction.DEBIT ? debitsByCurrency : creditsByCurrency;
            bucket.merge(entry.currency(), entry.amount(), BigDecimal::add);
        }

        Map<String, BigDecimal> allCurrencies = new HashMap<>(debitsByCurrency);
        allCurrencies.putAll(creditsByCurrency);
        for (String currency : allCurrencies.keySet()) {
            BigDecimal debitTotal = debitsByCurrency.getOrDefault(currency, BigDecimal.ZERO);
            BigDecimal creditTotal = creditsByCurrency.getOrDefault(currency, BigDecimal.ZERO);
            if (debitTotal.compareTo(creditTotal) != 0) {
                throw new UnprocessableException(
                        "Unbalanced journal for currency " + currency + ": debits=" + debitTotal + " credits=" + creditTotal);
            }
        }
    }
}
