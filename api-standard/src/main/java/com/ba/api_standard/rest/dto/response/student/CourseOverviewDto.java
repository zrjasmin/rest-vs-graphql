package com.ba.api_standard.rest.dto.response.student;

import com.ba.api_standard.testcase.result.CourseOverviewResult;

import java.util.List;

public record CourseOverviewDto(
        CourseInfoDto courseInfoDto,
        String enrollmentStatus,
        ProgressDto progress,
        List<LessonSummaryDto> lessons,
        NextAssignmentDto nextAssignment

) {

    public record CourseInfoDto(
         long id,
         String title,
         String description,
         String level,
         InstructorDto  instructor
    ) { }

    public record InstructorDto(
            String name,
            String email
    ) {}

    public record ProgressDto(
            int submitted,
            int total,
            int progress
    ){}

    public record LessonSummaryDto(
            long lessonId,
            String title,
            int position,
            int assignmentCount
    ) {}

    public record NextAssignmentDto(
            Long id,
            String title,
            String dueDate,
            Integer daysLeft
    ) {}



}
