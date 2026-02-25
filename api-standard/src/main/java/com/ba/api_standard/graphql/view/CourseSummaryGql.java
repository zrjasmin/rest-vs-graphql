package com.ba.api_standard.graphql.view;

import com.ba.core.model.Course;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Profile("graphql")
public record CourseSummaryGql(
        long instructorId,
        List<Course> courses,
        List<CourseCountEntry> enrollmentCountsByCourseId,
        List<CourseStatusCountEntry>  statusCountsByCourseId,
        List<CourseCountEntry> assignmentCountsByCourseId,
        List<CourseCountEntry> submissionCountsByCourseId
) {

    public record CourseCountEntry(Long courseId, Integer count) {}

    public record CourseStatusCountEntry(Long courseId, StatusCount status) {}

    public record StatusCount(int active, int completed) {}

    public static CourseSummaryGql from(InstructorCourseSummaryResult r) {
        return new CourseSummaryGql(
                r.instructorId(),
                r.courses(),

                r.enrollmentCountsByCourseId().entrySet().stream()
                        .map(e -> new CourseCountEntry(
                                e.getKey(),
                                e.getValue()
                        )).toList(),

                r.statusCountsByCourseId().entrySet().stream()
                        .map(e -> new CourseStatusCountEntry(
                                e.getKey(),
                                new StatusCount(e.getValue().active(),
                                        e.getValue().completed())
                        )).toList(),

                r.assignmentCountsByCourseId().entrySet().stream()
                        .map(e-> new CourseCountEntry(
                                e.getKey(),
                                e.getValue()
                        )).toList(),
                r.submissionCountsByCourseId().entrySet().stream()
                        .map(e -> new CourseCountEntry(
                                e.getKey(),
                                e.getValue()
                        )).toList()
        );
    }
}
