package com.ba.api_standard.graphql.controller.testcase;

import com.ba.api_standard.graphql.view.CourseOverviewGql;
import com.ba.api_standard.testcase.CourseOverviewTestCase;
import com.ba.api_standard.testcase.result.CourseOverviewResult;
import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.test.tester.GraphQlTester;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Profile("graphql")
class CourseOverviewTestCaseControllerTest {

    @Autowired
    GraphQlTester graphQlTester;

    @MockBean
    CourseOverviewTestCase testCase;

    @Test
    void courseOverview_delegatesToTestCase_andReturnsMappedGql() {
        // Arrange
        CourseOverviewTestCase testCase = mock(CourseOverviewTestCase.class);
        CourseOverviewTestCaseController controller = new CourseOverviewTestCaseController(testCase);

        long userId = 10L;
        long courseId = 20L;


        // Minimaler Result für Mapping:
        // WICHTIG: Falls CourseOverviewGql.from(...) mehr Felder liest (z.B. course.getTitle()),
        // musst du die entsprechenden Getter hier stubs hinzufügen.
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(courseId);

        Lesson l1 = mock(Lesson.class);
        Lesson l2 = mock(Lesson.class);
        when(l1.getId()).thenReturn(100L);
        when(l2.getId()).thenReturn(200L);

        var next = new CourseOverviewResult.NextAssignment(
                10L,
                "A1",
                "2026-03-10T10:00:00+01:00",
                8
        );

        CourseOverviewResult rm = new CourseOverviewResult(
                course,
                EnrollmentStatus.ACTIVE,
                new CourseOverviewResult.Progress(2, 5, 40),
                List.of(l1, l2),
                Map.of(100L, 3, 200L, 1),
                next
        );

        when(testCase.getCourseOverview(courseId, userId)).thenReturn(rm);

        // Expected (gleiches Mapping wie im Controller)
        CourseOverviewGql expected = CourseOverviewGql.from(rm);

        // Act
        CourseOverviewGql actual = controller.courseOverview(userId, courseId);

        // Assert
        verify(testCase).getCourseOverview(courseId, userId);
        assertThat(actual).isEqualTo(expected);
        verifyNoMoreInteractions(testCase);
    }
}
