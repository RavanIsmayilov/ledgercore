package com.ravan.ledgercore.transaction.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravan.ledgercore.audit.service.AuditService;
import com.ravan.ledgercore.common.exception.ConflictException;
import com.ravan.ledgercore.common.exception.NotFoundException;
import com.ravan.ledgercore.common.exception.UnprocessableException;
import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.idempotency.model.IdempotencyRecord;
import com.ravan.ledgercore.idempotency.service.IdempotencyService;
import com.ravan.ledgercore.ledger.model.Direction;
import com.ravan.ledgercore.ledger.model.JournalEntry;
import com.ravan.ledgercore.ledger.repository.JournalEntryRepository;
import com.ravan.ledgercore.ledger.service.EntryLine;
import com.ravan.ledgercore.outbox.model.OutboxEventType;
import com.ravan.ledgercore.outbox.service.OutboxService;
import com.ravan.ledgercore.transaction.dto.TransactionResponse;
import com.ravan.ledgercore.transaction.mapper.TransactionMapper;
import com.ravan.ledgercore.transaction.model.JournalTransaction;
import com.ravan.ledgercore.transaction.model.Reversal;
import com.ravan.ledgercore.transaction.model.TransactionStatus;
import com.ravan.ledgercore.transaction.repository.JournalTransactionRepository;
import com.ravan.ledgercore.transaction.repository.ReversalRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReversalService {

    private static final String OPERATION_REVERSE = "REVERSE_TRANSACTION";

    private final JournalTransactionRepository transactionRepository;
    private final JournalEntryRepository entryRepository;
    private final ReversalRepository reversalRepository;
    private final PostingEngine postingEngine;
    private final IdempotencyService idempotencyService;
    private final AuditService auditService;
    private final OutboxService outboxService;
    private final TransactionMapper transactionMapper;
    private final ObjectMapper objectMapper;

    public ReversalService(JournalTransactionRepository transactionRepository, JournalEntryRepository entryRepository,
                            ReversalRepository reversalRepository, PostingEngine postingEngine,
                            IdempotencyService idempotencyService, AuditService auditService,
                            OutboxService outboxService, TransactionMapper transactionMapper,
                            ObjectMapper objectMapper) {
        this.transactionRepository = transactionRepository;
        this.entryRepository = entryRepository;
        this.reversalRepository = reversalRepository;
        this.postingEngine = postingEngine;
        this.idempotencyService = idempotencyService;
        this.auditService = auditService;
        this.outboxService = outboxService;
        this.transactionMapper = transactionMapper;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TransactionResponse reverse(UUID tenantId, UUID originalTransactionId, String reason, String idempotencyKey) {
        IdempotencyRecord record = idempotencyService.beginOrReplay(tenantId, OPERATION_REVERSE, idempotencyKey,
                Map.of("originalTransactionId", originalTransactionId.toString(), "reason", reason));

        JournalTransaction original = transactionRepository.findByIdAndTenantId(originalTransactionId, tenantId)
                .orElseThrow(() -> new NotFoundException("Transaction not found: " + originalTransactionId));

        if (original.getStatus() != TransactionStatus.POSTED) {
            throw new UnprocessableException("Only POSTED transactions can be reversed");
        }
        if (reversalRepository.existsByOriginalTransactionId(originalTransactionId)) {
            throw new ConflictException("ALREADY_REVERSED", "Transaction has already been reversed");
        }

        List<JournalEntry> originalEntries = entryRepository.findByTransactionId(originalTransactionId);
        List<EntryLine> reversedLines = originalEntries.stream()
                .map(e -> new EntryLine(e.getAccountId(), opposite(e.getDirection()), e.getAmount(), e.getCurrency(),
                        "Reversal of " + original.getReference()))
                .toList();

        UUID actorId = CurrentUser.userId();
        PostingEngine.PostedResult result = postingEngine.post(tenantId, reversedLines, original.getReference(),
                idempotencyKey, "Reversal: " + reason, Instant.now());
        JournalTransaction reversalTransaction = result.transaction();

        original.setStatus(TransactionStatus.REVERSED);

        try {
            reversalRepository.saveAndFlush(new Reversal(originalTransactionId, reversalTransaction.getId(), reason, actorId));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("ALREADY_REVERSED", "Transaction has already been reversed");
        }

        auditService.record(tenantId, actorId, "TRANSACTION_REVERSED", "TRANSACTION", reversalTransaction.getId(),
                Map.of("originalTransactionId", originalTransactionId.toString(), "reason", reason));
        outboxService.append("TRANSACTION", reversalTransaction.getId(), tenantId, OutboxEventType.TRANSACTION_REVERSED,
                Map.of("originalTransactionId", originalTransactionId.toString(),
                        "reversalTransactionId", reversalTransaction.getId().toString()));

        TransactionResponse response = transactionMapper.toResponse(reversalTransaction, result.entries());
        idempotencyService.complete(record, toMap(response), 201);
        return response;
    }

    private Direction opposite(Direction direction) {
        return direction == Direction.DEBIT ? Direction.CREDIT : Direction.DEBIT;
    }

    private Map<String, Object> toMap(TransactionResponse response) {
        return objectMapper.convertValue(response, new TypeReference<Map<String, Object>>() {
        });
    }
}
