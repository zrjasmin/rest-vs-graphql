package com.ba.core.readmodel;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

/*
public record StudentDashboardReadModel(
        StudentInfo student,
        List<ActiveEnrollment> activeEnrollments,
        TaskTotals totals
) {

    public record StudentInfo(
            long studentId,
            String name,
            String email
    ) {}

    public record ActiveEnrollment(
            long enrollmentId,
            long courseId,
            String courseTitle,
            long lessonCount,
            List<UpcomingAssignment> upcomingAssignments // pro Kurs, sortiert
    ) {}

    public record UpcomingAssignment(
            long assignmentId,
            String assignmentTitle,
            OffsetDateTime dueDate
    ) {}

    public record TaskTotals(
            int openUpcoming,
            int openOverdue
    ) {}
}
*/