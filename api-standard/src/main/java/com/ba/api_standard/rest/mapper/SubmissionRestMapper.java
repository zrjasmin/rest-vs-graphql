package com.ba.api_standard.rest.mapper;

import com.ba.core.model.Submission;
import com.ba.api_standard.rest.dto.response.common.SubmissionDto;
import org.springframework.context.annotation.Profile;

@Profile("rest")
public final class SubmissionRestMapper {

    private SubmissionRestMapper() {

    }

    public static SubmissionDto toDto(Submission s) {
        return new SubmissionDto(
                s.getId(),
                s.getSubmittedAt(),
                s.getPointsAwarded(),
                s.getGradedAt()
        );
    }
}
