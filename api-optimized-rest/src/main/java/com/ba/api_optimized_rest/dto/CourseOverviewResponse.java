package com.ba.api_optimized_rest.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record CourseOverviewResponse(
        long id,
        String title,
        String description,
        InstructorDto instructor,
        String enrollmentStatus,
        ProgressDto progress,
        List<LessonDto> lessons,
        NextAssignmentViewDto nextAssignment
) {

    public record InstructorDto(long id, String name, String email) {}

    public record ProgressDto(long submitted, long total, int progress) {}

    public record LessonDto(long id, String title, int position, int assignmentsCount) {}

    public record NextAssignmentViewDto(
            Long id,
            String title,
            String dueDate,
            Integer daysLeft) {
    }
}