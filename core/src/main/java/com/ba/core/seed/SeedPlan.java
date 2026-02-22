package com.ba.core.seed;

public record SeedPlan(

        String name,

        // Users
        int instructors,
        int students,

        // Course structure
        int coursesTotal,
        int lessonsPerCourse,
        int assignmentsPerLesson,

        // Distribution
        int studentsPerCourse,          // z.B. 50 Enrollments pro Kurs
        int submissionsPerAssignment,   // z.B. 40 pro Assignment

        // Determinismus
        long randomSeed
) {
    public SeedPlan {
        if (studentsPerCourse < 0) throw new IllegalArgumentException("studentsPerCourse < 0");
        if (submissionsPerAssignment < 0) throw new IllegalArgumentException("submissionsPerAssignment < 0");
        if (submissionsPerAssignment > studentsPerCourse) {
            throw new IllegalArgumentException("submissionsPerAssignment cannot exceed studentsPerCourse (unique constraint)");
        }
    }
}
