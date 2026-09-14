package com.ravan.ledgercore.outbox.service;

import com.ravan.ledgercore.outbox.model.OutboxEvent;
import com.ravan.ledgercore.outbox.model.OutboxEventType;
import com.ravan.ledgercore.outbox.repository.OutboxEventRepository;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxService(OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void append(String aggregateType, UUID aggregateId, UUID tenantId,
                        OutboxEventType eventType, Map<String, Object> payload) {
        String correlationId = MDC.get("correlationId");
        OutboxEvent event = new OutboxEvent(aggregateType, aggregateId, tenantId, eventType, payload, correlationId);
        outboxEventRepository.save(event);
    }
}
