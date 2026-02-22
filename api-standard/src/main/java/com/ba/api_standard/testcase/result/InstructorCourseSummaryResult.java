package com.ba.api_standard.testcase.result;

import com.ba.core.model.Course;

import java.util.List;
import java.util.Map;

public record InstructorCourseSummaryResult(
        long instructorId,
        List<Course> courses,
        Map<Long, Integer> enrollmentCountsByCourseId,
        Map<Long, StatusCount> statusCountsByCourseId,
        Map<Long, Integer> assignmentCountsByCourseId,
        Map<Long, Integer> submissionCountsByCourseId
) {
    public record StatusCount(int active, int completed) {}

}
