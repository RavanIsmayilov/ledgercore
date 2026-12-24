package com.ravan.ledgercore.audit.web;

import com.ravan.ledgercore.audit.dto.AuditEventResponse;
import com.ravan.ledgercore.audit.mapper.AuditEventMapper;
import com.ravan.ledgercore.audit.model.AuditEvent;
import com.ravan.ledgercore.audit.repository.AuditEventRepository;
import com.ravan.ledgercore.common.web.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/audit-events")
public class AuditController {

    private final AuditEventRepository auditEventRepository;
    private final AuditEventMapper auditEventMapper;

    public AuditController(AuditEventRepository auditEventRepository, AuditEventMapper auditEventMapper) {
        this.auditEventRepository = auditEventRepository;
        this.auditEventMapper = auditEventMapper;
    }

    @GetMapping
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN', 'AUDITOR')")
    public PageResponse<AuditEventResponse> list(
            @PathVariable UUID tenantId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<AuditEvent> page = auditEventRepository.findByTenantId(tenantId, pageable);
        return PageResponse.from(page.map(auditEventMapper::toResponse));
    }
}
