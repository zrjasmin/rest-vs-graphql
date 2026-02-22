package com.ba.api_standard.rest.dto.response.common;

import java.time.OffsetDateTime;

public record SubmissionDto(
        long id,
        OffsetDateTime submittedAt,
        Integer pointsAwarded,
        OffsetDateTime gradedAt
) {
}
