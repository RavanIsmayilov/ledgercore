package com.ravan.ledgercore.account.service;

import com.ravan.ledgercore.account.model.AccountStatus;
import com.ravan.ledgercore.account.model.AccountType;
import com.ravan.ledgercore.account.model.LedgerAccount;
import com.ravan.ledgercore.account.repository.AccountRepository;
import com.ravan.ledgercore.audit.service.AuditService;
import com.ravan.ledgercore.common.exception.NotFoundException;
import com.ravan.ledgercore.common.exception.UnprocessableException;
import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.outbox.model.OutboxEventType;
import com.ravan.ledgercore.outbox.service.OutboxService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountCodeGenerator codeGenerator;
    private final AuditService auditService;
    private final OutboxService outboxService;

    public AccountService(AccountRepository accountRepository, AccountCodeGenerator codeGenerator,
                           AuditService auditService, OutboxService outboxService) {
        this.accountRepository = accountRepository;
        this.codeGenerator = codeGenerator;
        this.auditService = auditService;
        this.outboxService = outboxService;
    }

    public LedgerAccount create(UUID tenantId, String name, AccountType type, String currency) {
        String code = codeGenerator.generate(tenantId);
        LedgerAccount account = new LedgerAccount(tenantId, code, name, type, currency.toUpperCase());
        account = accountRepository.save(account);
        auditService.record(tenantId, CurrentUser.userId(), "ACCOUNT_CREATED", "ACCOUNT", account.getId(),
                Map.of("code", code, "type", type.name(), "currency", account.getCurrency()));
        return account;
    }

    @Transactional(readOnly = true)
    public LedgerAccount getByIdForTenant(UUID tenantId, UUID accountId) {
        return accountRepository.findByIdAndTenantId(accountId, tenantId)
                .orElseThrow(() -> new NotFoundException("Account not found: " + accountId));
    }

    @Transactional(readOnly = true)
    public Page<LedgerAccount> list(UUID tenantId, Pageable pageable) {
        return accountRepository.findByTenantId(tenantId, pageable);
    }

    public LedgerAccount freeze(UUID tenantId, UUID accountId) {
        LedgerAccount account = getByIdForTenant(tenantId, accountId);
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new UnprocessableException("Cannot freeze a closed account");
        }
        account.setStatus(AccountStatus.FROZEN);
        auditService.record(tenantId, CurrentUser.userId(), "ACCOUNT_FROZEN", "ACCOUNT", account.getId(), Map.of());
        outboxService.append("ACCOUNT", account.getId(), tenantId, OutboxEventType.ACCOUNT_FROZEN,
                Map.of("accountId", account.getId().toString(), "code", account.getCode()));
        return account;
    }

    public LedgerAccount unfreeze(UUID tenantId, UUID accountId) {
        LedgerAccount account = getByIdForTenant(tenantId, accountId);
        if (account.getStatus() != AccountStatus.FROZEN) {
            throw new UnprocessableException("Only a frozen account can be unfrozen");
        }
        account.setStatus(AccountStatus.ACTIVE);
        auditService.record(tenantId, CurrentUser.userId(), "ACCOUNT_UNFROZEN", "ACCOUNT", account.getId(), Map.of());
        outboxService.append("ACCOUNT", account.getId(), tenantId, OutboxEventType.ACCOUNT_UNFROZEN,
                Map.of("accountId", account.getId().toString(), "code", account.getCode()));
        return account;
    }

    public LedgerAccount close(UUID tenantId, UUID accountId) {
        LedgerAccount account = getByIdForTenant(tenantId, accountId);
        if (account.getCurrentDebit().compareTo(account.getCurrentCredit()) != 0) {
            throw new UnprocessableException("Cannot close an account with a non-zero net balance");
        }
        account.setStatus(AccountStatus.CLOSED);
        auditService.record(tenantId, CurrentUser.userId(), "ACCOUNT_CLOSED", "ACCOUNT", account.getId(), Map.of());
        outboxService.append("ACCOUNT", account.getId(), tenantId, OutboxEventType.ACCOUNT_CLOSED,
                Map.of("accountId", account.getId().toString(), "code", account.getCode()));
        return account;
    }
}
