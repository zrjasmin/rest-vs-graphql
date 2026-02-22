package com.ba.api_standard.testcase.result;

import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;

import java.util.List;
import java.util.Map;

public record CourseOverviewResult(
        Course course,
        EnrollmentStatus enrollmentStatus,
        Progress progress,
        List<Lesson> lessons,
        Map<Long, Integer> assignmentCountsByLessonId
) {
    public record Progress(int submitted, int total, int progress) {

    }


}
