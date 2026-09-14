package com.ravan.ledgercore.reporting.dto;

import java.time.LocalDate;

public record DailyVolumePoint(
        LocalDate day,
        long transactionCount
) {
}
