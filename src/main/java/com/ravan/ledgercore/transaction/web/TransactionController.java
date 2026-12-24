package com.ravan.ledgercore.transaction.web;

import com.ravan.ledgercore.common.exception.ApiException;
import com.ravan.ledgercore.common.web.PageResponse;
import com.ravan.ledgercore.transaction.dto.PostTransactionRequest;
import com.ravan.ledgercore.transaction.dto.ReverseTransactionRequest;
import com.ravan.ledgercore.transaction.dto.TransactionResponse;
import com.ravan.ledgercore.transaction.repository.TransactionFilter;
import com.ravan.ledgercore.transaction.service.ReversalService;
import com.ravan.ledgercore.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final ReversalService reversalService;

    public TransactionController(TransactionService transactionService, ReversalService reversalService) {
        this.transactionService = transactionService;
        this.reversalService = reversalService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN', 'OPERATOR')")
    public TransactionResponse post(@PathVariable UUID tenantId, @Valid @RequestBody PostTransactionRequest request,
                                     @RequestHeader("Idempotency-Key") String idempotencyKey) {
        requireIdempotencyKey(idempotencyKey);
        return transactionService.post(tenantId, request, idempotencyKey);
    }

    @PostMapping("/{transactionId}/reversals")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN', 'OPERATOR')")
    public TransactionResponse reverse(@PathVariable UUID tenantId, @PathVariable UUID transactionId,
                                        @Valid @RequestBody ReverseTransactionRequest request,
                                        @RequestHeader("Idempotency-Key") String idempotencyKey) {
        requireIdempotencyKey(idempotencyKey);
        return reversalService.reverse(tenantId, transactionId, request.reason(), idempotencyKey);
    }

    @GetMapping("/{transactionId}")
    @PreAuthorize("@tenantSecurity.isMember(#tenantId)")
    public TransactionResponse get(@PathVariable UUID tenantId, @PathVariable UUID transactionId) {
        return transactionService.getForTenant(tenantId, transactionId);
    }

    @GetMapping
    @PreAuthorize("@tenantSecurity.isMember(#tenantId)")
    public PageResponse<TransactionResponse> search(
            @PathVariable UUID tenantId, TransactionFilter filter,
            @PageableDefault(size = 20, sort = "effectiveAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(transactionService.search(tenantId, filter, pageable));
    }

    private void requireIdempotencyKey(String key) {
        if (key == null || key.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MISSING_IDEMPOTENCY_KEY", "Idempotency-Key header is required");
        }
    }
}
