package com.ravan.ledgercore.audit.mapper;

import com.ravan.ledgercore.audit.dto.AuditEventResponse;
import com.ravan.ledgercore.audit.model.AuditEvent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditEventMapper {
    AuditEventResponse toResponse(AuditEvent event);
}
