package com.ravan.ledgercore.identity.mapper;

import com.ravan.ledgercore.identity.dto.UserResponse;
import com.ravan.ledgercore.identity.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}
