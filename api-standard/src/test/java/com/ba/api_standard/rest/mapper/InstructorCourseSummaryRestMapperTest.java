package com.ba.api_standard.rest.mapper;

import com.ba.api_standard.rest.dto.response.instructor.CourseSummaryDto;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult.StatusCount;
import com.ba.core.model.Course;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ActiveProfiles("rest")
class InstructorCourseSummaryRestMapperTest {

    @Test
    void toDto_mapsCountsPerCourse_andDefaultsMissingEntriesToZero() {
        // Arrange
        Course c1 = mock(Course.class);
        when(c1.getId()).thenReturn(101L);
        when(c1.getTitle()).thenReturn("C1");

        Course c2 = mock(Course.class);
        when(c2.getId()).thenReturn(202L);
        when(c2.getTitle()).thenReturn("C2");

        long instructorId = 7L;

        // Only provide values for c1; c2 should default to zeros
        Map<Long, Integer> enrollmentCounts = Map.of(101L, 2);
        Map<Long, StatusCount> statusCounts = Map.of(101L, new StatusCount(1, 1));
        Map<Long, Integer> assignmentCounts = Map.of(101L, 3);
        Map<Long, Integer> submissionCounts = Map.of(101L, 4);

        InstructorCourseSummaryResult result = new InstructorCourseSummaryResult(
                instructorId,
                List.of(c1, c2),
                enrollmentCounts,
                statusCounts,
                assignmentCounts,
                submissionCounts
        );

        // Act
        CourseSummaryDto dto = InstructorCourseSummaryRestMapper.toDto(result);

        // Assert
        assertThat(dto.instrcutorId()).isEqualTo(instructorId);
        assertThat(dto.course()).hasSize(2);

        // c1 mapped from maps
        assertThat(dto.course()).anySatisfy(cd -> {
            if (cd.courseId() == 101L) {
                assertThat(cd.courseTitle()).isEqualTo("C1");
                assertThat(cd.enrollmentsCount()).isEqualTo(2);
                assertThat(cd.activeEnrollmentCount()).isEqualTo(1);
                assertThat(cd.completedEnrollmentCount()).isEqualTo(1);
                assertThat(cd.assignmentsCount()).isEqualTo(3);
                assertThat(cd.submissionCount()).isEqualTo(4);
            }
        });

        // c2 defaults
        assertThat(dto.course()).anySatisfy(cd -> {
            if (cd.courseId() == 202L) {
                assertThat(cd.courseTitle()).isEqualTo("C2");
                assertThat(cd.enrollmentsCount()).isEqualTo(0);
                assertThat(cd.activeEnrollmentCount()).isEqualTo(0);
                assertThat(cd.completedEnrollmentCount()).isEqualTo(0);
                assertThat(cd.assignmentsCount()).isEqualTo(0);
                assertThat(cd.submissionCount()).isEqualTo(0);
            }
        });
    }

    @Test
    void toDto_mapsAllCourses_independentOfOrder() {
        // Arrange
        Course c1 = mock(Course.class);
        when(c1.getId()).thenReturn(1L);
        when(c1.getTitle()).thenReturn("Alpha");

        Course c2 = mock(Course.class);
        when(c2.getId()).thenReturn(2L);
        when(c2.getTitle()).thenReturn("Beta");

        InstructorCourseSummaryResult result = new InstructorCourseSummaryResult(
                99L,
                List.of(c2, c1), // reversed order on purpose
                Map.of(1L, 10, 2L, 20),
                Map.of(1L, new StatusCount(7, 3), 2L, new StatusCount(18, 2)),
                Map.of(1L, 5, 2L, 6),
                Map.of(1L, 50, 2L, 60)
        );

        // Act
        CourseSummaryDto dto = InstructorCourseSummaryRestMapper.toDto(result);

        // Assert (order should follow input courses list)
        assertThat(dto.course())
                .extracting(CourseSummaryDto.CourseDetailDto::courseId)
                .containsExactly(2L, 1L);

        assertThat(dto.course())
                .anySatisfy(cd -> {
                    if (cd.courseId() == 1L) {
                        assertThat(cd.courseTitle()).isEqualTo("Alpha");
                        assertThat(cd.enrollmentsCount()).isEqualTo(10);
                        assertThat(cd.activeEnrollmentCount()).isEqualTo(7);
                        assertThat(cd.completedEnrollmentCount()).isEqualTo(3);
                        assertThat(cd.assignmentsCount()).isEqualTo(5);
                        assertThat(cd.submissionCount()).isEqualTo(50);
                    }
                });

        assertThat(dto.course())
                .anySatisfy(cd -> {
                    if (cd.courseId() == 2L) {
                        assertThat(cd.courseTitle()).isEqualTo("Beta");
                        assertThat(cd.enrollmentsCount()).isEqualTo(20);
                        assertThat(cd.activeEnrollmentCount()).isEqualTo(18);
                        assertThat(cd.completedEnrollmentCount()).isEqualTo(2);
                        assertThat(cd.assignmentsCount()).isEqualTo(6);
                        assertThat(cd.submissionCount()).isEqualTo(60);
                    }
                });
    }
}
