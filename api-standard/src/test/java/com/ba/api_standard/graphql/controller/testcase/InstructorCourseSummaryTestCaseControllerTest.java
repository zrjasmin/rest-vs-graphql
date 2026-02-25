package com.ba.api_standard.graphql.controller.testcase;

import com.ba.api_standard.graphql.view.CourseSummaryGql;
import com.ba.api_standard.testcase.InstructorCourseSummaryTestCase;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult.StatusCount;
import com.ba.core.model.Course;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@Profile("graphql")
class InstructorCourseSummaryTestCaseControllerTest {

    @Test
    void instructorCourseSummary_delegatesToTestCase_andReturnsMappedGql() {
        // Arrange
        InstructorCourseSummaryTestCase testCase = mock(InstructorCourseSummaryTestCase.class);
        InstructorCourseSummaryTestCaseController controller =
                new InstructorCourseSummaryTestCaseController(testCase);

        long instructorId = 7L;

        // Course ist oft eine JPA-Entity -> mock reicht für diesen Unit-Test
        Course c1 = Mockito.mock(Course.class);
        Course c2 = Mockito.mock(Course.class);
        when(c1.getId()).thenReturn(101L);
        when(c2.getId()).thenReturn(102L);

        InstructorCourseSummaryResult rm = new InstructorCourseSummaryResult(
                instructorId,
                List.of(c1, c2),
                Map.of(101L, 3, 102L, 5), // enrollments
                Map.of(101L, new StatusCount(2, 1), 102L, new StatusCount(4, 1)), // statusCounts
                Map.of(101L, 7, 102L, 9), // assignments
                Map.of(101L, 11, 102L, 13) // submissions
        );

        when(testCase.getSummary(instructorId)).thenReturn(rm);

        // Act
        CourseSummaryGql actual = controller.instructorCourseSummary(instructorId);

        // Assert: delegation
        verify(testCase).getSummary(instructorId);
        verifyNoMoreInteractions(testCase);

        // Assert: mapping (gleiches Mapping wie im Controller)
        CourseSummaryGql expected = CourseSummaryGql.from(rm);

        // Wenn CourseSummaryGql ein record ist, passt equals().
        // Wenn es eine normale Klasse ist, ggf. auf recursive comparison wechseln:
        // assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        assertThat(actual).isEqualTo(expected);
    }
}

