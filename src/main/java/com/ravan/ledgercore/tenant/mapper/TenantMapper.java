package com.ravan.ledgercore.tenant.mapper;

import com.ravan.ledgercore.tenant.dto.TenantResponse;
import com.ravan.ledgercore.tenant.model.Tenant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TenantMapper {
    TenantResponse toResponse(Tenant tenant);
}
