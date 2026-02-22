package com.ba.api_optimized_rest.dto;

import java.util.List;

public record CourseOverviewResponse(
        long id,
        String title,
        String description,
        InstructorDto instructor,
        String enrollmentStatus,
        ProgressDto progress,
        List<LessonDto> lessons
) {

    public record InstructorDto(long id, String name, String email) {}

    public record ProgressDto(long submitted, long total, int progress) {}

    public record LessonDto(long id, String title, int position, int assignmentsCount) {}

}