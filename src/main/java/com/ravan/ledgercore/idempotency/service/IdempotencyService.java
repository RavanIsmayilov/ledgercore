package com.ravan.ledgercore.idempotency.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravan.ledgercore.common.exception.ConflictException;
import com.ravan.ledgercore.idempotency.model.IdempotencyRecord;
import com.ravan.ledgercore.idempotency.model.IdempotencyStatus;
import com.ravan.ledgercore.idempotency.repository.IdempotencyRecordRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Service
public class IdempotencyService {

    private final IdempotencyRecordRepository repository;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;

    public IdempotencyService(IdempotencyRecordRepository repository, ObjectMapper objectMapper,
                               MeterRegistry meterRegistry) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.meterRegistry = meterRegistry;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public IdempotencyRecord beginOrReplay(UUID tenantId, String operation, String idempotencyKey, Object requestPayload) {
        String requestHash = hash(requestPayload);

        IdempotencyRecord existing = repository
                .findByTenantIdAndOperationAndIdempotencyKey(tenantId, operation, idempotencyKey)
                .orElse(null);

        if (existing != null) {
            if (!existing.getRequestHash().equals(requestHash)) {
                throw new ConflictException("IDEMPOTENCY_KEY_REUSED",
                        "Idempotency key already used with a different request payload");
            }
            if (existing.getStatus() == IdempotencyStatus.COMPLETED) {
                meterRegistry.counter("ledgercore.idempotency.hits").increment();
                throw new IdempotentReplayException(existing.getResponseBody(), existing.getResponseStatus());
            }
            throw new ConflictException("REQUEST_IN_PROGRESS",
                    "An identical request is already being processed, retry shortly");
        }

        IdempotencyRecord record = new IdempotencyRecord(tenantId, operation, idempotencyKey, requestHash);
        try {
            return repository.saveAndFlush(record);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("REQUEST_IN_PROGRESS",
                    "An identical request is already being processed, retry shortly");
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void complete(IdempotencyRecord record, Map<String, Object> responseBody, int responseStatus) {
        record.setStatus(IdempotencyStatus.COMPLETED);
        record.setResponseBody(responseBody);
        record.setResponseStatus(responseStatus);
        record.setCompletedAt(Instant.now());
    }

    private String hash(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(json.getBytes(StandardCharsets.UTF_8)));
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new UncheckedIOException(ex);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
