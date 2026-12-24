package com.ravan.ledgercore.reporting.web;

import com.ravan.ledgercore.common.web.PageResponse;
import com.ravan.ledgercore.reporting.dto.CurrencyTotals;
import com.ravan.ledgercore.reporting.dto.DailyVolumePoint;
import com.ravan.ledgercore.reporting.dto.StatementPage;
import com.ravan.ledgercore.reporting.dto.TrialBalanceRow;
import com.ravan.ledgercore.reporting.service.ReportingService;
import com.ravan.ledgercore.transaction.dto.TransactionResponse;
import com.ravan.ledgercore.transaction.model.TransactionStatus;
import com.ravan.ledgercore.transaction.repository.TransactionFilter;
import com.ravan.ledgercore.transaction.service.TransactionService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/reports")
@PreAuthorize("@tenantSecurity.isMember(#tenantId)")
public class ReportingController {

    private final ReportingService reportingService;
    private final TransactionService transactionService;

    public ReportingController(ReportingService reportingService, TransactionService transactionService) {
        this.reportingService = reportingService;
        this.transactionService = transactionService;
    }

    @GetMapping("/trial-balance")
    public PageResponse<TrialBalanceRow> trialBalance(@PathVariable UUID tenantId, Pageable pageable) {
        return PageResponse.from(reportingService.trialBalance(tenantId, pageable));
    }

    @GetMapping("/totals")
    public List<CurrencyTotals> totals(@PathVariable UUID tenantId) {
        return reportingService.totalsByCurrency(tenantId);
    }

    @GetMapping("/accounts/{accountId}/statement")
    public StatementPage statement(@PathVariable UUID tenantId, @PathVariable UUID accountId,
                                    @RequestParam(required = false) Instant cursor) {
        return reportingService.accountStatement(tenantId, accountId, cursor);
    }

    @GetMapping("/daily-volume")
    public List<DailyVolumePoint> dailyVolume(@PathVariable UUID tenantId,
                                               @RequestParam Instant from, @RequestParam Instant to) {
        return reportingService.dailyVolume(tenantId, from, to);
    }

    @GetMapping("/failed-transactions")
    public PageResponse<TransactionResponse> failedTransactions(
            @PathVariable UUID tenantId,
            @PageableDefault(size = 20, sort = "effectiveAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(transactionService.search(tenantId, TransactionFilter.ofStatus(TransactionStatus.FAILED), pageable));
    }

    @GetMapping("/reversed-transactions")
    public PageResponse<TransactionResponse> reversedTransactions(
            @PathVariable UUID tenantId,
            @PageableDefault(size = 20, sort = "effectiveAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(transactionService.search(tenantId, TransactionFilter.ofStatus(TransactionStatus.REVERSED), pageable));
    }
}
