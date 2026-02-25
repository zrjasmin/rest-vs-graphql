package com.ba.api_standard.rest.mapper;

import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import com.ba.api_standard.rest.dto.response.instructor.CourseSummaryDto;
import org.springframework.context.annotation.Profile;

@Profile("rest")
public final class InstructorCourseSummaryRestMapper {
    private InstructorCourseSummaryRestMapper() {}

    public static CourseSummaryDto toDto(InstructorCourseSummaryResult r) {

        var instructorId = r.instructorId();

        var courses = r.courses().stream()
                .map(course -> {
                    long courseId = course.getId(); // oder course.id()

                    int enrollmentCount =
                            r.enrollmentCountsByCourseId()
                                    .getOrDefault(courseId, 0);

                    var statusCount =
                            r.statusCountsByCourseId()
                                    .getOrDefault(courseId,
                                            new InstructorCourseSummaryResult.StatusCount(0, 0));

                    int assignmentCount =
                            r.assignmentCountsByCourseId()
                                    .getOrDefault(courseId, 0);

                    int submissionCount =
                            r.submissionCountsByCourseId()
                                    .getOrDefault(courseId, 0);

                    return new CourseSummaryDto.CourseDetailDto(
                            courseId,
                            course.getTitle(), // oder course.title()
                            enrollmentCount,
                            statusCount.active(),
                            statusCount.completed(),
                            assignmentCount,
                            submissionCount
                    );
                }
        ).toList();



        return new CourseSummaryDto(
                instructorId,
                courses
        );

    }
}
