package com.ba.api_standard.rest.dto.response.common;

public record UserDto(
        long id,
        String name,
        String email,
        String role

) {
}
