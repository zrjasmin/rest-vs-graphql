package com.ba.core.readmodel;

import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;


import java.util.List;
/*
public record CourseOverviewReadModel(
        CourseInfo course,                     // Titel, Beschreibung, Level, Instructor
        EnrollmentStatus enrollmentStatus, // ACTIVE / COMPLETED / NONE
        Progress progress,                 // Fortschritt des Users
        List<LessonSummary> lessons        // Lessons + Assignment-Anzahl
) {
    public record CourseInfo(
            Long id,
            String title,
            String description,
            String level,
            InstructorInfo instructor
    ) {}
    public record InstructorInfo(
            Long id,
            String name,
            String email
    ) {}


    public record LessonSummary(
            long lessonId,
            String title,
            int position,
            int assignmentCount) {

    }

    public record Progress(
            int submittedAssignments,
            int totalAssignments
    ) {
    }



}
*/