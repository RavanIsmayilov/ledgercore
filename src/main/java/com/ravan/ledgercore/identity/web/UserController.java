package com.ravan.ledgercore.identity.web;

import com.ravan.ledgercore.common.security.CurrentUser;
import com.ravan.ledgercore.identity.dto.UserResponse;
import com.ravan.ledgercore.identity.mapper.UserMapper;
import com.ravan.ledgercore.identity.model.User;
import com.ravan.ledgercore.identity.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping("/me")
    public UserResponse me() {
        User user = userService.getById(CurrentUser.userId());
        return userMapper.toResponse(user);
    }
}
