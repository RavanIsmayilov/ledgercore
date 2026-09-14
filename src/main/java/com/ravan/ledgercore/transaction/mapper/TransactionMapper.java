package com.ravan.ledgercore.transaction.mapper;

import com.ravan.ledgercore.ledger.model.JournalEntry;
import com.ravan.ledgercore.transaction.dto.EntryResponse;
import com.ravan.ledgercore.transaction.dto.TransactionResponse;
import com.ravan.ledgercore.transaction.model.JournalTransaction;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    EntryResponse toEntryResponse(JournalEntry entry);

    default TransactionResponse toResponse(JournalTransaction transaction, List<JournalEntry> entries) {
        List<EntryResponse> entryResponses = entries.stream().map(this::toEntryResponse).toList();
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTenantId(),
                transaction.getReference(),
                transaction.getExternalReference(),
                transaction.getIdempotencyKey(),
                transaction.getDescription(),
                transaction.getStatus(),
                transaction.getEffectiveAt(),
                transaction.getPostedAt(),
                transaction.getVersion(),
                transaction.getCreatedAt(),
                entryResponses
        );
    }
}
