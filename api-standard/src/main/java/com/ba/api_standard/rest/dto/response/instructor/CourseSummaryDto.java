package com.ba.api_standard.rest.dto.response.instructor;

import java.util.List;

public record CourseSummaryDto(
        long instrcutorId,
        List<CourseDetailDto> course

) {

    public record CourseDetailDto(
       long courseId,
       String courseTitle,
       int enrollmentsCount,
       int activeEnrollmentCount,
       int completedEnrollmentCount,
       int assignmentsCount,
       int submissionCount
    ) {}
}
