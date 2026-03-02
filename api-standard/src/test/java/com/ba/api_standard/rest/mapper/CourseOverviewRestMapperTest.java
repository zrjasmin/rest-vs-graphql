package com.ba.api_standard.rest.mapper;

import com.ba.api_standard.rest.dto.response.student.CourseOverviewDto;
import com.ba.api_standard.testcase.result.CourseOverviewResult;
import com.ba.api_standard.testcase.result.CourseOverviewResult.Progress;
import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import com.ba.core.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ActiveProfiles("rest")
class CourseOverviewRestMapperTest {

    @Test
    void toDto_mapsCourseInstructorProgressLessons_andDefaultsMissingAssignmentCountsToZero() {
        // Arrange
        User instructor = mock(User.class);
        when(instructor.getName()).thenReturn("Instructor Name");
        when(instructor.getEmail()).thenReturn("inst@mail.com");

        Course course = mock(Course.class);
        when(course.getId()).thenReturn(10L);
        when(course.getTitle()).thenReturn("Course Title");
        when(course.getDescription()).thenReturn("Course Desc");
        when(course.getLevel()).thenReturn("BEGINNER"); // falls level bei dir String ist
        when(course.getInstructor()).thenReturn(instructor);

        Lesson l1 = mock(Lesson.class);
        when(l1.getId()).thenReturn(101L);
        when(l1.getTitle()).thenReturn("L1");
        when(l1.getPosition()).thenReturn(1);

        Lesson l2 = mock(Lesson.class);
        when(l2.getId()).thenReturn(102L);
        when(l2.getTitle()).thenReturn("L2");
        when(l2.getPosition()).thenReturn(2);

        // Map enthält nur Count für l1 -> l2 soll default 0 bekommen
        Map<Long, Integer> assignmentCounts = Map.of(101L, 3);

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
                assignmentCounts,
                next
        );

        // Act
        CourseOverviewDto dto = CourseOverviewRestMapper.toDto(result);

        // Assert: CourseInfo
        assertThat(dto.courseInfoDto()).isNotNull();
        assertThat(dto.courseInfoDto().id()).isEqualTo(10L);
        assertThat(dto.courseInfoDto().title()).isEqualTo("Course Title");
        assertThat(dto.courseInfoDto().description()).isEqualTo("Course Desc");
        assertThat(dto.courseInfoDto().level()).isEqualTo("BEGINNER");

        assertThat(dto.courseInfoDto().instructor()).isNotNull();
        assertThat(dto.courseInfoDto().instructor().name()).isEqualTo("Instructor Name");
        assertThat(dto.courseInfoDto().instructor().email()).isEqualTo("inst@mail.com");

        // Assert: EnrollmentStatus as String
        assertThat(dto.enrollmentStatus()).isEqualTo("ACTIVE");

        // Assert: Progress
        assertThat(dto.progress().submitted()).isEqualTo(2);
        assertThat(dto.progress().total()).isEqualTo(5);
        assertThat(dto.progress().progress()).isEqualTo(40);

        // Assert: Lessons + assignmentCounts (default 0)
        assertThat(dto.lessons()).hasSize(2);

        assertThat(dto.lessons())
                .anySatisfy(lsn -> {
                    assertThat(lsn.lessonId()).isEqualTo(101L);
                    assertThat(lsn.title()).isEqualTo("L1");
                    assertThat(lsn.position()).isEqualTo(1);
                    assertThat(lsn.assignmentCount()).isEqualTo(3);
                });

        assertThat(dto.lessons())
                .anySatisfy(lsn -> {
                    assertThat(lsn.lessonId()).isEqualTo(102L);
                    assertThat(lsn.title()).isEqualTo("L2");
                    assertThat(lsn.position()).isEqualTo(2);
                    assertThat(lsn.assignmentCount()).isEqualTo(0); // default
                });
    }
}
