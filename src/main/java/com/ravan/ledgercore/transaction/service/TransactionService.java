package com.ravan.ledgercore.transaction.service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.ravan.ledgercore.audit.service.AuditService;
import com.ravan.ledgercore.common.exception.NotFoundException;
import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.idempotency.model.IdempotencyRecord;
import com.ravan.ledgercore.idempotency.service.IdempotencyService;
import com.ravan.ledgercore.ledger.model.JournalEntry;
import com.ravan.ledgercore.ledger.repository.JournalEntryRepository;
import com.ravan.ledgercore.ledger.service.EntryLine;
import com.ravan.ledgercore.outbox.model.OutboxEventType;
import com.ravan.ledgercore.outbox.service.OutboxService;
import com.ravan.ledgercore.transaction.dto.EntryLineRequest;
import com.ravan.ledgercore.transaction.dto.PostTransactionRequest;
import com.ravan.ledgercore.transaction.dto.TransactionResponse;
import com.ravan.ledgercore.transaction.mapper.TransactionMapper;
import com.ravan.ledgercore.transaction.model.JournalTransaction;
import com.ravan.ledgercore.transaction.repository.JournalTransactionRepository;
import com.ravan.ledgercore.transaction.repository.TransactionFilter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private static final String OPERATION_POST = "POST_TRANSACTION";

    private final JournalTransactionRepository transactionRepository;
    private final JournalEntryRepository entryRepository;
    private final PostingEngine postingEngine;
    private final IdempotencyService idempotencyService;
    private final AuditService auditService;
    private final OutboxService outboxService;
    private final TransactionMapper transactionMapper;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;

    public TransactionService(JournalTransactionRepository transactionRepository, JournalEntryRepository entryRepository,
                               PostingEngine postingEngine, IdempotencyService idempotencyService,
                               AuditService auditService, OutboxService outboxService,
                               TransactionMapper transactionMapper, ObjectMapper objectMapper,
                               MeterRegistry meterRegistry) {
        this.transactionRepository = transactionRepository;
        this.entryRepository = entryRepository;
        this.postingEngine = postingEngine;
        this.idempotencyService = idempotencyService;
        this.auditService = auditService;
        this.outboxService = outboxService;
        this.transactionMapper = transactionMapper;
        this.objectMapper = objectMapper;
        this.meterRegistry = meterRegistry;
    }

    @Transactional
    public TransactionResponse post(UUID tenantId, PostTransactionRequest request, String idempotencyKey) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            TransactionResponse response = doPost(tenantId, request, idempotencyKey);
            meterRegistry.counter("ledgercore.transactions.posted").increment();
            return response;
        } catch (RuntimeException ex) {
            meterRegistry.counter("ledgercore.transactions.failed").increment();
            throw ex;
        } finally {
            sample.stop(meterRegistry.timer("ledgercore.transactions.posting.duration"));
        }
    }

    private TransactionResponse doPost(UUID tenantId, PostTransactionRequest request, String idempotencyKey) {
        IdempotencyRecord record = idempotencyService.beginOrReplay(tenantId, OPERATION_POST, idempotencyKey, request);

        List<EntryLine> lines = toEntryLines(request.entries());
        UUID actorId = CurrentUser.userId();
        Instant effectiveAt = request.effectiveAt() != null ? request.effectiveAt() : Instant.now();

        PostingEngine.PostedResult result = postingEngine.post(tenantId, lines, request.externalReference(),
                idempotencyKey, request.description(), effectiveAt);
        JournalTransaction transaction = result.transaction();

        auditService.record(tenantId, actorId, "TRANSACTION_POSTED", "TRANSACTION", transaction.getId(),
                Map.of("reference", transaction.getReference(), "description", request.description(),
                        "entryCount", result.entries().size()));
        outboxService.append("TRANSACTION", transaction.getId(), tenantId, OutboxEventType.TRANSACTION_POSTED,
                Map.of("transactionId", transaction.getId().toString(), "reference", transaction.getReference()));

        TransactionResponse response = transactionMapper.toResponse(transaction, result.entries());
        idempotencyService.complete(record, toMap(response), 201);
        return response;
    }

    @Transactional(readOnly = true)
    public TransactionResponse getForTenant(UUID tenantId, UUID transactionId) {
        JournalTransaction transaction = transactionRepository.findByIdAndTenantId(transactionId, tenantId)
                .orElseThrow(() -> new NotFoundException("Transaction not found: " + transactionId));
        List<JournalEntry> entries = entryRepository.findByTransactionId(transaction.getId());
        return transactionMapper.toResponse(transaction, entries);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> search(UUID tenantId, TransactionFilter filter, Pageable pageable) {
        Page<JournalTransaction> page = transactionRepository.findAll(filter.within(tenantId), pageable);
        Map<UUID, List<JournalEntry>> entries = entryRepository
                .findByTransactionIdIn(page.map(JournalTransaction::getId).getContent()).stream()
                .collect(Collectors.groupingBy(JournalEntry::getTransactionId));
        return page.map(transaction -> transactionMapper.toResponse(transaction,
                entries.getOrDefault(transaction.getId(), List.of())));
    }

    private List<EntryLine> toEntryLines(List<EntryLineRequest> requests) {
        return requests.stream()
                .map(r -> new EntryLine(r.accountId(), r.direction(), normalize(r.amount()), r.currency(), r.description()))
                .toList();
    }

    private BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(4, RoundingMode.HALF_UP);
    }

    private Map<String, Object> toMap(TransactionResponse response) {
        return objectMapper.convertValue(response, new TypeReference<Map<String, Object>>() {
        });
    }
}
