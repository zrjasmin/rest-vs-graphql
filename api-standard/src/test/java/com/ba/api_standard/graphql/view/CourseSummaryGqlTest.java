package com.ba.api_standard.graphql.view;

import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult.StatusCount;
import com.ba.core.model.Course;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
@Profile("graphql")
class CourseSummaryGqlTest {

    @Test
    void from_mapsInstructorIdCoursesAndAllCountLists() {
        // Arrange
        long instructorId = 7L;

        Course c1 = mock(Course.class);
        Course c2 = mock(Course.class);

        var result = new InstructorCourseSummaryResult(
                instructorId,
                List.of(c1, c2),
                Map.of(101L, 3, 102L, 5),                          // enrollmentCountsByCourseId
                Map.of(101L, new StatusCount(2, 1), 102L, new StatusCount(4, 1)), // statusCountsByCourseId
                Map.of(101L, 7, 102L, 9),                          // assignmentCountsByCourseId
                Map.of(101L, 11, 102L, 13)                         // submissionCountsByCourseId
        );

        // Act
        CourseSummaryGql gql = CourseSummaryGql.from(result);

        // Assert basic fields
        assertThat(gql.instructorId()).isEqualTo(instructorId);
        assertThat(gql.courses()).containsExactly(c1, c2);

        // Assert counts (order independent)
        assertThat(gql.enrollmentCountsByCourseId())
                .extracting(CourseSummaryGql.CourseCountEntry::courseId,
                        CourseSummaryGql.CourseCountEntry::count)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(101L, 3),
                        org.assertj.core.groups.Tuple.tuple(102L, 5)
                );

        assertThat(gql.assignmentCountsByCourseId())
                .extracting(CourseSummaryGql.CourseCountEntry::courseId,
                        CourseSummaryGql.CourseCountEntry::count)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(101L, 7),
                        org.assertj.core.groups.Tuple.tuple(102L, 9)
                );

        assertThat(gql.submissionCountsByCourseId())
                .extracting(CourseSummaryGql.CourseCountEntry::courseId,
                        CourseSummaryGql.CourseCountEntry::count)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(101L, 11),
                        org.assertj.core.groups.Tuple.tuple(102L, 13)
                );

        assertThat(gql.statusCountsByCourseId())
                .satisfies(list -> {
                    assertThat(list)
                            .anyMatch(e -> e.courseId().equals(101L)
                                    && e.status().active() == 2
                                    && e.status().completed() == 1);

                    assertThat(list)
                            .anyMatch(e -> e.courseId().equals(102L)
                                    && e.status().active() == 4
                                    && e.status().completed() == 1);
                });
    }
}
