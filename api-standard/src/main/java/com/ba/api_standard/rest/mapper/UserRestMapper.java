package com.ba.api_standard.rest.mapper;

import com.ba.core.model.User;
import com.ba.api_standard.rest.dto.response.common.UserDto;

public final class UserRestMapper {

    private UserRestMapper(){

    }

    public static UserDto toDto(User u) {
        return new UserDto(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getRole().name()
        );
    }
}
