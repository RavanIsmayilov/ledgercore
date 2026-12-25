package com.ravan.ledgercore.reconciliation.service;

import com.ravan.ledgercore.account.model.LedgerAccount;
import com.ravan.ledgercore.account.repository.AccountRepository;
import com.ravan.ledgercore.audit.service.AuditService;
import com.ravan.ledgercore.common.exception.ConflictException;
import com.ravan.ledgercore.common.exception.NotFoundException;
import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.ledger.model.Direction;
import com.ravan.ledgercore.ledger.repository.JournalEntryRepository;
import com.ravan.ledgercore.outbox.model.OutboxEventType;
import com.ravan.ledgercore.outbox.service.OutboxService;
import com.ravan.ledgercore.reconciliation.model.ReconciliationDiscrepancy;
import com.ravan.ledgercore.reconciliation.model.ReconciliationRun;
import com.ravan.ledgercore.reconciliation.model.ReconciliationStatus;
import com.ravan.ledgercore.reconciliation.repository.ReconciliationDiscrepancyRepository;
import com.ravan.ledgercore.reconciliation.repository.ReconciliationRunRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
public class ReconciliationService {

    private static final int ACCOUNT_PAGE_SIZE = 200;

    private final ReconciliationRunRepository runRepository;
    private final ReconciliationDiscrepancyRepository discrepancyRepository;
    private final AccountRepository accountRepository;
    private final JournalEntryRepository entryRepository;
    private final AuditService auditService;
    private final OutboxService outboxService;
    private final MeterRegistry meterRegistry;

    public ReconciliationService(ReconciliationRunRepository runRepository,
                                  ReconciliationDiscrepancyRepository discrepancyRepository,
                                  AccountRepository accountRepository, JournalEntryRepository entryRepository,
                                  AuditService auditService, OutboxService outboxService, MeterRegistry meterRegistry) {
        this.runRepository = runRepository;
        this.discrepancyRepository = discrepancyRepository;
        this.accountRepository = accountRepository;
        this.entryRepository = entryRepository;
        this.auditService = auditService;
        this.outboxService = outboxService;
        this.meterRegistry = meterRegistry;
    }

    @Transactional
    public ReconciliationRun run(UUID tenantId, LocalDate periodStart, LocalDate periodEnd) {
        if (runRepository.existsByTenantIdAndStatus(tenantId, ReconciliationStatus.RUNNING)) {
            throw new ConflictException("RECONCILIATION_IN_PROGRESS",
                    "A reconciliation run is already in progress for this tenant");
        }

        ReconciliationRun run;
        try {
            run = runRepository.saveAndFlush(new ReconciliationRun(tenantId, periodStart, periodEnd));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("RECONCILIATION_IN_PROGRESS",
                    "A reconciliation run is already in progress for this tenant");
        }

        BigDecimal expectedTotal = BigDecimal.ZERO;
        BigDecimal actualTotal = BigDecimal.ZERO;
        int discrepancyCount = 0;

        Pageable pageable = PageRequest.of(0, ACCOUNT_PAGE_SIZE);
        Page<LedgerAccount> page;
        do {
            page = accountRepository.findByTenantId(tenantId, pageable);
            for (LedgerAccount account : page.getContent()) {
                BigDecimal expectedDebit = entryRepository.sumByAccountAndDirection(account.getId(), Direction.DEBIT);
                BigDecimal expectedCredit = entryRepository.sumByAccountAndDirection(account.getId(), Direction.CREDIT);
                BigDecimal actualDebit = account.getCurrentDebit();
                BigDecimal actualCredit = account.getCurrentCredit();

                expectedTotal = expectedTotal.add(expectedDebit).subtract(expectedCredit);
                actualTotal = actualTotal.add(actualDebit).subtract(actualCredit);

                if (expectedDebit.compareTo(actualDebit) != 0 || expectedCredit.compareTo(actualCredit) != 0) {
                    discrepancyRepository.save(new ReconciliationDiscrepancy(run.getId(), account.getId(),
                            expectedDebit, expectedCredit, actualDebit, actualCredit));
                    discrepancyCount++;
                }
            }
            pageable = pageable.next();
        } while (page.hasNext());

        run.setExpectedTotal(expectedTotal);
        run.setActualTotal(actualTotal);
        run.setDifference(expectedTotal.subtract(actualTotal).abs());
        run.setAccountsChecked((int) page.getTotalElements());
        run.setDiscrepancyCount(discrepancyCount);
        run.setStatus(ReconciliationStatus.COMPLETED);
        run.setCompletedAt(Instant.now());

        UUID actorId = CurrentUser.userId();
        auditService.record(tenantId, actorId, "RECONCILIATION_COMPLETED", "RECONCILIATION_RUN", run.getId(),
                Map.of("discrepancyCount", discrepancyCount, "difference", run.getDifference().toString()));
        outboxService.append("RECONCILIATION_RUN", run.getId(), tenantId, OutboxEventType.RECONCILIATION_COMPLETED,
                Map.of("reconciliationRunId", run.getId().toString(), "discrepancyCount", discrepancyCount));

        if (discrepancyCount > 0) {
            meterRegistry.counter("ledgercore.reconciliation.discrepancies").increment(discrepancyCount);
            outboxService.append("RECONCILIATION_RUN", run.getId(), tenantId,
                    OutboxEventType.RECONCILIATION_DISCREPANCY_FOUND,
                    Map.of("reconciliationRunId", run.getId().toString(), "discrepancyCount", discrepancyCount));
        }

        return run;
    }

    @Transactional
    public void rebuildAccountProjection(UUID tenantId, UUID accountId) {
        LedgerAccount account = accountRepository.findByIdAndTenantId(accountId, tenantId)
                .orElseThrow(() -> new NotFoundException("Account not found: " + accountId));
        BigDecimal debit = entryRepository.sumByAccountAndDirection(accountId, Direction.DEBIT);
        BigDecimal credit = entryRepository.sumByAccountAndDirection(accountId, Direction.CREDIT);
        account.setCurrentDebit(debit);
        account.setCurrentCredit(credit);
        auditService.record(tenantId, CurrentUser.userId(), "ACCOUNT_PROJECTION_REBUILT", "ACCOUNT", accountId,
                Map.of("debit", debit.toString(), "credit", credit.toString()));
    }

    @Transactional(readOnly = true)
    public ReconciliationRun getForTenant(UUID tenantId, UUID runId) {
        return runRepository.findByIdAndTenantId(runId, tenantId)
                .orElseThrow(() -> new NotFoundException("Reconciliation run not found: " + runId));
    }

    @Transactional(readOnly = true)
    public Page<ReconciliationRun> history(UUID tenantId, Pageable pageable) {
        return runRepository.findByTenantId(tenantId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ReconciliationDiscrepancy> discrepancies(UUID tenantId, UUID runId, Pageable pageable) {
        getForTenant(tenantId, runId);
        return discrepancyRepository.findByReconciliationRunId(runId, pageable);
    }
}
