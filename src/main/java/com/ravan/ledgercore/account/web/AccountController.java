package com.ravan.ledgercore.account.web;

import com.ravan.ledgercore.account.dto.AccountResponse;
import com.ravan.ledgercore.account.dto.CreateAccountRequest;
import com.ravan.ledgercore.account.mapper.AccountMapper;
import com.ravan.ledgercore.account.model.LedgerAccount;
import com.ravan.ledgercore.account.service.AccountService;
import com.ravan.ledgercore.common.web.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AccountMapper accountMapper;

    public AccountController(AccountService accountService, AccountMapper accountMapper) {
        this.accountService = accountService;
        this.accountMapper = accountMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN')")
    public AccountResponse create(@PathVariable UUID tenantId, @Valid @RequestBody CreateAccountRequest request) {
        LedgerAccount account = accountService.create(tenantId, request.name(), request.type(), request.currency());
        return accountMapper.toResponse(account);
    }

    @GetMapping("/{accountId}")
    @PreAuthorize("@tenantSecurity.isMember(#tenantId)")
    public AccountResponse get(@PathVariable UUID tenantId, @PathVariable UUID accountId) {
        return accountMapper.toResponse(accountService.getByIdForTenant(tenantId, accountId));
    }

    @GetMapping
    @PreAuthorize("@tenantSecurity.isMember(#tenantId)")
    public PageResponse<AccountResponse> list(@PathVariable UUID tenantId, Pageable pageable) {
        Page<LedgerAccount> page = accountService.list(tenantId, pageable);
        return PageResponse.from(page.map(accountMapper::toResponse));
    }

    @PostMapping("/{accountId}/freeze")
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN')")
    public AccountResponse freeze(@PathVariable UUID tenantId, @PathVariable UUID accountId) {
        return accountMapper.toResponse(accountService.freeze(tenantId, accountId));
    }

    @PostMapping("/{accountId}/unfreeze")
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN')")
    public AccountResponse unfreeze(@PathVariable UUID tenantId, @PathVariable UUID accountId) {
        return accountMapper.toResponse(accountService.unfreeze(tenantId, accountId));
    }

    @PostMapping("/{accountId}/close")
    @PreAuthorize("@tenantSecurity.hasRole(#tenantId, 'OWNER', 'ADMIN')")
    public AccountResponse close(@PathVariable UUID tenantId, @PathVariable UUID accountId) {
        return accountMapper.toResponse(accountService.close(tenantId, accountId));
    }
}
