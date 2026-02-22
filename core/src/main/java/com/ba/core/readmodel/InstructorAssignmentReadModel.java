package com.ba.core.readmodel;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
/*
public record InstructorAssignmentReadModel(
        AssignmentInfo assignment,
        Double averagePoints, // null wenn keine Bewertungen
        List<SubmissionRow> submissions
) {
    public record AssignmentInfo(
            long assignmentId,
            String title,
            String description,
            int maxPoints,
            OffsetDateTime dueDate
    ) {}

    public record SubmissionRow(
            long submissionId,
            long studentId,
            String studentName,
            String studentEmail,
            Integer pointsAwarded, // null wenn ungraded
            OffsetDateTime gradedAt       // null wenn ungraded
    ) {}
}*/