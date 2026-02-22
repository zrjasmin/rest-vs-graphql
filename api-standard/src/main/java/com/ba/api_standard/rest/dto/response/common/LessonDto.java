package com.ba.api_standard.rest.dto.response.common;

public record LessonDto(
        long id,
        String title,
        int position,
        String content
) {
}
