package com.ravan.ledgercore.audit.service;

import com.ravan.ledgercore.audit.model.AuditEvent;
import com.ravan.ledgercore.audit.repository.AuditEventRepository;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class AuditService {

    private final AuditEventRepository auditEventRepository;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(UUID tenantId, UUID actorId, String action, String entityType,
                        UUID entityId, Map<String, Object> metadata) {
        String correlationId = MDC.get("correlationId");
        AuditEvent event = new AuditEvent(tenantId, actorId, action, entityType, entityId, correlationId, metadata);
        auditEventRepository.save(event);
    }
}
