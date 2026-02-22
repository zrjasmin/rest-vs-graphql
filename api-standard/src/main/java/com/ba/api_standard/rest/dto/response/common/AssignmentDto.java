package com.ba.api_standard.rest.dto.response.common;

import java.time.OffsetDateTime;

public record AssignmentDto(
        long id,
        String title,
        OffsetDateTime dueDate,
        int maxPoints
) {
}
