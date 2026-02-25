package com.ba.api_standard.rest.controller;

import com.ba.core.model.User;
import com.ba.core.service.UserService;
import com.ba.api_standard.rest.dto.response.common.UserDto;
import com.ba.api_standard.rest.mapper.UserRestMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("rest")
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(
            UserService userService
    ) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    public UserDto getUser(@PathVariable long userId) {
        User user = userService.getUserById(userId);
        return UserRestMapper.toDto(user);
    }
}
