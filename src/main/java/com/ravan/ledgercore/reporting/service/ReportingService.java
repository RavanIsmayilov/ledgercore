package com.ravan.ledgercore.reporting.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravan.ledgercore.account.model.LedgerAccount;
import com.ravan.ledgercore.account.repository.AccountRepository;
import com.ravan.ledgercore.ledger.model.JournalEntry;
import com.ravan.ledgercore.ledger.repository.JournalEntryRepository;
import com.ravan.ledgercore.reporting.dto.CurrencyTotals;
import com.ravan.ledgercore.reporting.dto.DailyVolumePoint;
import com.ravan.ledgercore.reporting.dto.StatementPage;
import com.ravan.ledgercore.reporting.dto.TrialBalanceRow;
import com.ravan.ledgercore.transaction.dto.EntryResponse;
import com.ravan.ledgercore.transaction.mapper.TransactionMapper;
import com.ravan.ledgercore.transaction.repository.JournalTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ReportingService {

    private static final int STATEMENT_PAGE_SIZE = 50;

    private final AccountRepository accountRepository;
    private final JournalEntryRepository entryRepository;
    private final JournalTransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final ReportCache reportCache;
    private final ObjectMapper objectMapper;

    public ReportingService(AccountRepository accountRepository, JournalEntryRepository entryRepository,
                             JournalTransactionRepository transactionRepository, TransactionMapper transactionMapper,
                             ReportCache reportCache, ObjectMapper objectMapper) {
        this.accountRepository = accountRepository;
        this.entryRepository = entryRepository;
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
        this.reportCache = reportCache;
        this.objectMapper = objectMapper;
    }

    public Page<TrialBalanceRow> trialBalance(UUID tenantId, Pageable pageable) {
        Page<LedgerAccount> accounts = accountRepository.findByTenantId(tenantId, pageable);
        return accounts.map(a -> new TrialBalanceRow(a.getId(), a.getCode(), a.getName(), a.getType(), a.getCurrency(),
                a.getCurrentDebit(), a.getCurrentCredit(), a.getCurrentDebit().subtract(a.getCurrentCredit())));
    }

    public List<CurrencyTotals> totalsByCurrency(UUID tenantId) {
        String key = "totals:" + tenantId;
        return reportCache.getOrCompute(key,
                objectMapper.getTypeFactory().constructCollectionType(List.class, CurrencyTotals.class),
                () -> accountRepository.totalsByCurrency(tenantId).stream()
                        .map(row -> new CurrencyTotals(row.getCurrency(), row.getTotalDebit(), row.getTotalCredit()))
                        .toList());
    }

    public StatementPage accountStatement(UUID tenantId, UUID accountId, Instant cursor) {
        accountRepository.findByIdAndTenantId(accountId, tenantId)
                .orElseThrow(() -> new com.ravan.ledgercore.common.exception.NotFoundException(
                        "Account not found: " + accountId));

        List<JournalEntry> entries = cursor == null
                ? entryRepository.findTop50ByAccountIdOrderByCreatedAtDesc(accountId)
                : entryRepository.findTop50ByAccountIdAndCreatedAtLessThanOrderByCreatedAtDesc(accountId, cursor);

        List<EntryResponse> responses = entries.stream().map(transactionMapper::toEntryResponse).toList();
        boolean hasMore = entries.size() == STATEMENT_PAGE_SIZE;
        Instant nextCursor = hasMore ? entries.get(entries.size() - 1).getCreatedAt() : null;
        return new StatementPage(responses, nextCursor, hasMore);
    }

    public List<DailyVolumePoint> dailyVolume(UUID tenantId, Instant from, Instant to) {
        return transactionRepository.dailyVolume(tenantId, from, to).stream()
                .map(row -> new DailyVolumePoint(row.getDay().atZone(ZoneOffset.UTC).toLocalDate(), row.getCount()))
                .toList();
    }
}
