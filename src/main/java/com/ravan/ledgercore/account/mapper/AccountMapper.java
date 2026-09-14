package com.ravan.ledgercore.account.mapper;

import com.ravan.ledgercore.account.dto.AccountResponse;
import com.ravan.ledgercore.account.model.LedgerAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    AccountResponse toResponse(LedgerAccount account);
}
