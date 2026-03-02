package com.ba.api_standard.graphql.view;

import com.ba.api_standard.testcase.result.CourseOverviewResult;
import com.ba.api_standard.testcase.result.CourseOverviewResult.Progress;
import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@Profile("graphql")
class CourseOverviewGqlTest {

    @Test
    void from_mapsAllFieldsCorrectly() {
        // Arrange
        Course course = mock(Course.class);
        Lesson l1 = mock(Lesson.class);
        Lesson l2 = mock(Lesson.class);

        var next = new CourseOverviewResult.NextAssignment(
                10L,
                "A1",
                "2026-03-10T10:00:00+01:00",
                8
        );

        CourseOverviewResult result = new CourseOverviewResult(
                course,
                EnrollmentStatus.ACTIVE,
                new Progress(2, 5, 40),
                List.of(l1, l2),
                Map.of(100L, 3, 200L, 1),
                next // <-- NEU
        );

        // Act
        CourseOverviewGql gql = CourseOverviewGql.from(result);

        // Assert
        assertThat(gql.course()).isEqualTo(course);
        assertThat(gql.enrollmentStatus()).isEqualTo(EnrollmentStatus.ACTIVE);

        assertThat(gql.progress().submitted()).isEqualTo(2);
        assertThat(gql.progress().total()).isEqualTo(5);
        assertThat(gql.progress().progress()).isEqualTo(40);

        assertThat(gql.lessons()).containsExactly(l1, l2);

        assertThat(gql.assignmentCountsByLessonId())
                .extracting("lessonId", "count")
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(100L, 3),
                        org.assertj.core.groups.Tuple.tuple(200L, 1)
                );

        // nextAssignment
        assertThat(gql.nextAssignment()).isNotNull();
        assertThat(gql.nextAssignment().id()).isEqualTo(10L);
        assertThat(gql.nextAssignment().title()).isEqualTo("A1");
        assertThat(gql.nextAssignment().dueDate()).isEqualTo("2026-03-10T10:00:00+01:00");
        assertThat(gql.nextAssignment().daysLeft()).isEqualTo(8);
    }

    @Test
    void from_handlesNullMap_asEmptyList() {
        // Arrange
        Course course = mock(Course.class);

        CourseOverviewResult result = new CourseOverviewResult(
                course,
                EnrollmentStatus.ACTIVE,
                new Progress(0, 0, 0),
                List.of(),
                null,
                null // <-- NEU
        );

        // Act
        CourseOverviewGql gql = CourseOverviewGql.from(result);

        // Assert
        assertThat(gql.assignmentCountsByLessonId()).isEmpty();
        assertThat(gql.nextAssignment()).isNull();
    }

    @Test
    void from_convertsNullCountToZero() {
        // Arrange
        Course course = mock(Course.class);

        Map<Long, Integer> map = new java.util.HashMap<>();
        map.put(100L, null);

        CourseOverviewResult result = new CourseOverviewResult(
                course,
                EnrollmentStatus.ACTIVE,
                new Progress(1, 2, 50),
                List.of(),
                map,
                null // <-- NEU
        );

        // Act
        CourseOverviewGql gql = CourseOverviewGql.from(result);

        // Assert
        assertThat(gql.assignmentCountsByLessonId())
                .singleElement()
                .satisfies(entry -> {
                    assertThat(entry.lessonId()).isEqualTo(100L);
                    assertThat(entry.count()).isEqualTo(0);
                });

        assertThat(gql.nextAssignment()).isNull();
    }
}