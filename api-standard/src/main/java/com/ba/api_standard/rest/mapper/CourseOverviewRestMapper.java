package com.ba.api_standard.rest.mapper;

import com.ba.api_standard.testcase.result.CourseOverviewResult;
import com.ba.api_standard.rest.dto.response.student.CourseOverviewDto;
import org.springframework.context.annotation.Profile;

@Profile("rest")
public final class CourseOverviewRestMapper {
    private CourseOverviewRestMapper(){}

    public static CourseOverviewDto toDto(CourseOverviewResult r) {
        var course = r.course();
        var instructor = course.getInstructor();

        var courseDto = new CourseOverviewDto.CourseInfoDto(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getLevel(),
                new CourseOverviewDto.InstructorDto(instructor.getName(), instructor.getEmail())
        );

        var lessons = r.lessons().stream()
                .map(lesson -> new CourseOverviewDto.LessonSummaryDto(
                        lesson.getId(),
                        lesson.getTitle(),
                        lesson.getPosition(),
                        r.assignmentCountsByLessonId().getOrDefault(lesson.getId(),0)
                )).toList();

        var progress = new CourseOverviewDto.ProgressDto(
                r.progress().submitted(),
                r.progress().total(),
                r.progress().progress()
        );

        var next = r.nextAssignment();
        CourseOverviewDto.NextAssignmentDto nextDto =
                next == null ? null :
                        new CourseOverviewDto.NextAssignmentDto(
                                next.id(),
                                next.title(),
                                next.dueDate(),
                                next.daysLeft()
                        );

        return new CourseOverviewDto(
                courseDto,
                r.enrollmentStatus().name(),
                progress,
                lessons,
                nextDto
        );
    }


}
