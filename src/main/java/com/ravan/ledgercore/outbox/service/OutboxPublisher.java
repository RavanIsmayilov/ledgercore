package com.ravan.ledgercore.outbox.service;

import com.ravan.ledgercore.common.config.RabbitConfig;
import com.ravan.ledgercore.outbox.model.OutboxEvent;
import com.ravan.ledgercore.outbox.repository.OutboxEventRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private static final int BATCH_SIZE = 50;
    private static final int MAX_ATTEMPTS = 10;

    private final OutboxEventRepository outboxEventRepository;
    private final RabbitTemplate rabbitTemplate;
    private final MeterRegistry meterRegistry;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository, RabbitTemplate rabbitTemplate,
                            MeterRegistry meterRegistry) {
        this.outboxEventRepository = outboxEventRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.meterRegistry = meterRegistry;
        meterRegistry.gauge("ledgercore.outbox.backlog", outboxEventRepository, r -> r.countByPublishedAtIsNull());
    }

    @Scheduled(fixedDelayString = "${ledgercore.outbox.poll-interval-ms:2000}")
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> batch = outboxEventRepository.lockNextUnpublishedBatch(PageRequest.of(0, BATCH_SIZE));
        for (OutboxEvent event : batch) {
            publishOne(event);
        }
    }

    private void publishOne(OutboxEvent event) {
        if (event.getCorrelationId() != null) {
            MDC.put("correlationId", event.getCorrelationId());
        }
        try {
            String routingKey = "event." + event.getEventType().name().toLowerCase();
            rabbitTemplate.convertAndSend(RabbitConfig.EVENTS_EXCHANGE, routingKey, event.getPayload(), message -> {
                message.getMessageProperties().setMessageId(event.getEventId().toString());
                if (event.getCorrelationId() != null) {
                    message.getMessageProperties().setCorrelationId(event.getCorrelationId());
                }
                return message;
            });
            event.setPublishedAt(Instant.now());
            meterRegistry.counter("ledgercore.outbox.published", "eventType", event.getEventType().name()).increment();
        } catch (Exception ex) {
            event.setAttempts(event.getAttempts() + 1);
            event.setLastError(ex.getMessage());
            log.error("Failed to publish outbox event {} (attempt {}): {}",
                    event.getEventId(), event.getAttempts(), ex.getMessage());
            if (event.getAttempts() >= MAX_ATTEMPTS) {
                log.error("Outbox event {} exceeded max attempts, leaving for manual inspection", event.getEventId());
            }
        } finally {
            MDC.remove("correlationId");
        }
    }
}
