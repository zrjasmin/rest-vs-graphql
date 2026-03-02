package com.ba.api_standard.graphql.view;

import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import com.ba.api_standard.testcase.result.CourseOverviewResult;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Map;

@Profile("graphql")
public record CourseOverviewGql(
        Course course,
        EnrollmentStatus enrollmentStatus,
        CourseProgress progress,
        List<Lesson> lessons,
        List<LessonAssignmentCount> assignmentCountsByLessonId,
        NextAssignment nextAssignment
) {

    public static CourseOverviewGql from(CourseOverviewResult r) {

        var map = r.assignmentCountsByLessonId();
        if (map == null) map = Map.of();

        var list = map.entrySet().stream()
                .map(e -> new LessonAssignmentCount(e.getKey(), e.getValue() == null ? 0 : e.getValue()))
                .toList();

        var next = r.nextAssignment();

        NextAssignment gqlNext = next == null ? null :
                new NextAssignment(
                        next.id(),
                        next.title(),
                        next.dueDate(),
                        next.daysLeft()
                );

        System.out.println("Map" +map);
        return new CourseOverviewGql(
                r.course(),
                r.enrollmentStatus(),
                new CourseProgress(
                        r.progress().submitted(),
                        r.progress().total(),
                        r.progress().progress()
                ),
                r.lessons(),
                list,
                gqlNext
        );
    }

    public record CourseProgress(int submitted, int total, int progress) {}

    public record LessonAssignmentCount(Long lessonId, Integer count) {}

    public record NextAssignment(
            Long id,
            String title,
            String dueDate,
            Integer daysLeft
    ) {}
}
