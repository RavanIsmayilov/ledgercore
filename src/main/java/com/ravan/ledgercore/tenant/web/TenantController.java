package com.ravan.ledgercore.tenant.web;

import com.ravan.ledgercore.tenant.dto.CreateTenantRequest;
import com.ravan.ledgercore.tenant.dto.TenantResponse;
import com.ravan.ledgercore.tenant.dto.WorkspaceResponse;
import com.ravan.ledgercore.tenant.mapper.TenantMapper;
import com.ravan.ledgercore.tenant.model.Tenant;
import com.ravan.ledgercore.tenant.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;
    private final TenantMapper tenantMapper;

    public TenantController(TenantService tenantService, TenantMapper tenantMapper) {
        this.tenantService = tenantService;
        this.tenantMapper = tenantMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TenantResponse create(@Valid @RequestBody CreateTenantRequest request) {
        Tenant tenant = tenantService.create(request.name(), request.slug(), request.baseCurrency());
        return tenantMapper.toResponse(tenant);
    }

    @GetMapping
    public List<WorkspaceResponse> listMine() {
        return tenantService.listMine();
    }

    @GetMapping("/{tenantId}")
    @PreAuthorize("@tenantSecurity.isMember(#tenantId)")
    public TenantResponse get(@PathVariable UUID tenantId) {
        return tenantMapper.toResponse(tenantService.getById(tenantId));
    }
}
