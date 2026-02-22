package com.ba.api_standard.rest.dto.response.common;

public record CourseDto(
        long id,
        String title,
        String description,
        String level
) {
}
