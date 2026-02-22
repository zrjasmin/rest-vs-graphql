package com.ba.api_optimized_rest.dto;

import java.util.List;

public record CourseSummaryResponse(
        long instructorId,
        List<CourseDetailDto> courses
) {

    public record CourseDetailDto(
            long id,
            String title,
            int enrollmentCount,
            int activeCount,
            int completedCount,
            int assignmentCount,
            int submissionCount
    ) {

    }
}
