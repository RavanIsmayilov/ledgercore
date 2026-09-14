package com.ravan.ledgercore.transaction.service;

import com.ravan.ledgercore.account.model.AccountStatus;
import com.ravan.ledgercore.account.model.LedgerAccount;
import com.ravan.ledgercore.account.repository.AccountRepository;
import com.ravan.ledgercore.common.exception.NotFoundException;
import com.ravan.ledgercore.common.exception.UnprocessableException;
import com.ravan.ledgercore.ledger.model.Direction;
import com.ravan.ledgercore.ledger.model.JournalEntry;
import com.ravan.ledgercore.ledger.repository.JournalEntryRepository;
import com.ravan.ledgercore.ledger.service.EntryLine;
import com.ravan.ledgercore.ledger.service.JournalValidator;
import com.ravan.ledgercore.transaction.model.JournalTransaction;
import com.ravan.ledgercore.transaction.model.TransactionStatus;
import com.ravan.ledgercore.transaction.repository.JournalTransactionRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class PostingEngine {

    private final AccountRepository accountRepository;
    private final JournalTransactionRepository transactionRepository;
    private final JournalEntryRepository entryRepository;
    private final JournalValidator journalValidator;
    private final TransactionReferenceGenerator referenceGenerator;

    public PostingEngine(AccountRepository accountRepository, JournalTransactionRepository transactionRepository,
                          JournalEntryRepository entryRepository, JournalValidator journalValidator,
                          TransactionReferenceGenerator referenceGenerator) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.entryRepository = entryRepository;
        this.journalValidator = journalValidator;
        this.referenceGenerator = referenceGenerator;
    }

    public record PostedResult(JournalTransaction transaction, List<JournalEntry> entries) {
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public PostedResult post(UUID tenantId, List<EntryLine> lines, String externalReference,
                              String idempotencyKey, String description, Instant effectiveAt) {
        journalValidator.validate(lines);

        List<UUID> accountIds = lines.stream().map(EntryLine::accountId).distinct()
                .sorted(Comparator.naturalOrder()).toList();
        List<LedgerAccount> lockedAccounts = accountRepository.lockAllByIdInOrderById(accountIds);
        Map<UUID, LedgerAccount> accountsById = lockedAccounts.stream()
                .collect(Collectors.toMap(LedgerAccount::getId, a -> a));

        if (accountsById.size() != accountIds.size()) {
            throw new NotFoundException("One or more accounts do not exist");
        }

        for (EntryLine line : lines) {
            LedgerAccount account = accountsById.get(line.accountId());
            if (!account.getTenantId().equals(tenantId)) {
                throw new UnprocessableException("Cross-tenant entries are forbidden");
            }
            if (account.getStatus() == AccountStatus.CLOSED) {
                throw new UnprocessableException("Account " + account.getCode() + " is closed and rejects new entries");
            }
            if (account.getStatus() == AccountStatus.FROZEN) {
                throw new UnprocessableException("Account " + account.getCode() + " is frozen and rejects postings");
            }
            if (!account.getCurrency().equals(line.currency())) {
                throw new UnprocessableException(
                        "Entry currency " + line.currency() + " does not match account currency " + account.getCurrency());
            }
        }

        JournalTransaction transaction = transactionRepository.save(new JournalTransaction(tenantId,
                referenceGenerator.generate(tenantId), externalReference, idempotencyKey, description, effectiveAt));

        List<JournalEntry> entries = lines.stream()
                .map(line -> entryRepository.save(new JournalEntry(transaction.getId(), line.accountId(),
                        line.direction(), line.amount(), line.currency(), line.description())))
                .toList();

        for (EntryLine line : lines) {
            LedgerAccount account = accountsById.get(line.accountId());
            if (line.direction() == Direction.DEBIT) {
                account.setCurrentDebit(account.getCurrentDebit().add(line.amount()));
            } else {
                account.setCurrentCredit(account.getCurrentCredit().add(line.amount()));
            }
        }

        transaction.setStatus(TransactionStatus.POSTED);
        transaction.setPostedAt(Instant.now());

        return new PostedResult(transaction, entries);
    }
}
