package com.ravan.ledgercore.tenant.service;

import com.ravan.ledgercore.audit.service.AuditService;
import com.ravan.ledgercore.common.exception.ConflictException;
import com.ravan.ledgercore.common.exception.NotFoundException;
import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.common.security.Role;
import com.ravan.ledgercore.tenant.dto.WorkspaceResponse;
import com.ravan.ledgercore.tenant.model.Membership;
import com.ravan.ledgercore.tenant.model.Tenant;
import com.ravan.ledgercore.tenant.repository.MembershipRepository;
import com.ravan.ledgercore.tenant.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class TenantService {

    private final TenantRepository tenantRepository;
    private final MembershipRepository membershipRepository;
    private final AuditService auditService;

    public TenantService(TenantRepository tenantRepository, MembershipRepository membershipRepository,
                          AuditService auditService) {
        this.tenantRepository = tenantRepository;
        this.membershipRepository = membershipRepository;
        this.auditService = auditService;
    }

    public Tenant create(String name, String slug, String baseCurrency) {
        if (tenantRepository.existsBySlug(slug)) {
            throw new ConflictException("SLUG_TAKEN", "Tenant slug already in use: " + slug);
        }
        Tenant tenant = tenantRepository.save(new Tenant(name, slug, baseCurrency.toUpperCase()));
        UUID actorId = CurrentUser.userId();
        membershipRepository.save(new Membership(tenant.getId(), actorId, Role.OWNER));
        auditService.record(tenant.getId(), actorId, "TENANT_CREATED", "TENANT", tenant.getId(),
                Map.of("slug", slug, "name", name));
        return tenant;
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> listMine() {
        return tenantRepository.findWorkspacesOf(CurrentUser.userId());
    }

    @Transactional(readOnly = true)
    public Tenant getById(UUID tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new NotFoundException("Tenant not found: " + tenantId));
    }
}
