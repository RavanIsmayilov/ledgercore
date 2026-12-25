package com.ravan.ledgercore.reconciliation.web;

import com.ravan.ledgercore.common.web.PageResponse;
import com.ravan.ledgercore.reconciliation.dto.DiscrepancyResponse;
import com.ravan.ledgercore.reconciliation.dto.ReconciliationRunResponse;
import com.ravan.ledgercore.reconciliation.dto.StartReconciliationRequest;
import com.ravan.ledgercore.reconciliation.model.ReconciliationDiscrepancy;
import com.ravan.ledgercore.reconciliation.model.ReconciliationRun;
import com.ravan.ledgercore.reconciliation.service.ReconciliationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/reconciliation-runs")
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    public ReconciliationController(ReconciliationService reconciliationService) {
        this.reconciliationService = reconciliationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN', 'AUDITOR')")
    public ReconciliationRunResponse start(@PathVariable UUID tenantId, @Valid @RequestBody StartReconciliationRequest request) {
        return toResponse(reconciliationService.run(tenantId, request.periodStart(), request.periodEnd()));
    }

    @GetMapping("/{runId}")
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN', 'AUDITOR')")
    public ReconciliationRunResponse get(@PathVariable UUID tenantId, @PathVariable UUID runId) {
        return toResponse(reconciliationService.getForTenant(tenantId, runId));
    }

    @GetMapping
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN', 'AUDITOR')")
    public PageResponse<ReconciliationRunResponse> history(
            @PathVariable UUID tenantId,
            @PageableDefault(size = 20, sort = "startedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(reconciliationService.history(tenantId, pageable).map(this::toResponse));
    }

    @GetMapping("/{runId}/discrepancies")
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN', 'AUDITOR')")
    public PageResponse<DiscrepancyResponse> discrepancies(@PathVariable UUID tenantId, @PathVariable UUID runId,
                                                             Pageable pageable) {
        return PageResponse.from(reconciliationService.discrepancies(tenantId, runId, pageable).map(this::toResponse));
    }

    @PostMapping("/accounts/{accountId}/rebuild-projection")
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN')")
    public void rebuildProjection(@PathVariable UUID tenantId, @PathVariable UUID accountId) {
        reconciliationService.rebuildAccountProjection(tenantId, accountId);
    }

    private ReconciliationRunResponse toResponse(ReconciliationRun run) {
        return new ReconciliationRunResponse(run.getId(), run.getTenantId(), run.getPeriodStart(), run.getPeriodEnd(),
                run.getStatus(), run.getExpectedTotal(), run.getActualTotal(), run.getDifference(),
                run.getAccountsChecked(), run.getDiscrepancyCount(), run.getStartedAt(), run.getCompletedAt());
    }

    private DiscrepancyResponse toResponse(ReconciliationDiscrepancy discrepancy) {
        return new DiscrepancyResponse(discrepancy.getId(), discrepancy.getAccountId(), discrepancy.getExpectedDebit(),
                discrepancy.getExpectedCredit(), discrepancy.getActualDebit(), discrepancy.getActualCredit(),
                discrepancy.getDifference(), discrepancy.getCreatedAt());
    }
}
