package com.ba.api_standard.testcase.result;

import com.ba.core.model.User;

import java.time.OffsetDateTime;
import java.util.List;

public record StudentDashboardResult(
        User student,
        List<ActiveEnrollmentResult> activeEnrollments,
        TaskTotals taskTotals
) {

    public record ActiveEnrollmentResult(
            long enrollmentId,
            long courseId,
            String courseTitle,
            int lessonCount,
            List<UpcomingAssignmentResult> upcomingAssignments
    ) {}

    public record UpcomingAssignmentResult(
            long assignmentId,
            String title,
            OffsetDateTime dueDate
    ) {}

    public record TaskTotals(
            int openUpcoming,
            int overdue
    ) {}
}