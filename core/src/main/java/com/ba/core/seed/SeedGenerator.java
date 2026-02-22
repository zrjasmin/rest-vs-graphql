package com.ba.core.seed;

import com.ba.core.model.*;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class SeedGenerator {

    public SeedData generate(SeedPlan plan, Clock clock) {
        Random rnd = new Random(plan.randomSeed());
        OffsetDateTime now = OffsetDateTime.now(clock);

        List<User> users = new ArrayList<>();
        List<Course> courses = new ArrayList<>();
        List<Lesson> lessons = new ArrayList<>();
        List<Assignment> assignments = new ArrayList<>();
        List<Enrollment> enrollments = new ArrayList<>();
        List<Submission> submissions = new ArrayList<>();

        // ----------------------------
        // 1) Users
        // ----------------------------
        for (int i = 1; i <= plan.instructors(); i++) {
            users.add(new User(
                    null,
                    "Instructor " + i,
                    "instructor" + i + "@test.com",
                    Role.INSTRUCTOR
            ));
        }

        for (int i = 1; i <= plan.students(); i++) {
            users.add(new User(
                    null,
                    "Student " + i,
                    "student" + i + "@test.com",
                    Role.STUDENT
            ));
        }

        List<User> instructors = users.stream()
                .filter(u -> u.getRole() == Role.INSTRUCTOR)
                .toList();

        List<User> students = users.stream()
                .filter(u -> u.getRole() == Role.STUDENT)
                .toList();

        if (students.size() < plan.studentsPerCourse()) {
            throw new IllegalArgumentException(
                    "Not enough students (" + students.size() + ") for studentsPerCourse=" + plan.studentsPerCourse()
            );
        }
        if (instructors.isEmpty()) {
            throw new IllegalArgumentException("Need at least 1 instructor");
        }

        // ----------------------------
        // 2) Courses (exact total) distributed across instructors
        // ----------------------------
        AtomicInteger courseCounter = new AtomicInteger(1);
        for (int c = 0; c < plan.coursesTotal(); c++) {
            User instructor = instructors.get(c % instructors.size());

            Course course = new Course(
                    "Course " + courseCounter.getAndIncrement(),
                    "Generated course",
                    instructor,
                    "BEGINNER"
            );
            courses.add(course);

            // Lessons per course (exact)
            for (int pos = 1; pos <= plan.lessonsPerCourse(); pos++) {
                Lesson lesson = new Lesson(
                        "Lesson " + pos,
                        pos,
                        "Generated content",
                        course
                );
                lessons.add(lesson);

                // Assignments per lesson (exact)
                for (int a = 1; a <= plan.assignmentsPerLesson(); a++) {
                    // mix past/future due dates -> upcoming + overdue cases exist
                    boolean future = rnd.nextBoolean();
                    OffsetDateTime dueDate = future
                            ? now.plusDays(1 + rnd.nextInt(30))
                            : now.minusDays(1 + rnd.nextInt(30));

                    Assignment assignment = new Assignment(
                            "Assignment " + a,
                            "Generated assignment",
                            dueDate,
                            100,
                            lesson
                    );
                    assignments.add(assignment);
                }
            }
        }

        // ----------------------------
        // 3) Enrollments: EXACT studentsPerCourse per course
        // ----------------------------
        // Also store mapping Course -> enrolled students so submissions stay consistent.
        Map<Course, List<User>> enrolledStudentsByCourse = new HashMap<>();

        for (Course course : courses) {
            List<User> chosen = pickUnique(students, plan.studentsPerCourse(), rnd);
            enrolledStudentsByCourse.put(course, chosen);

            for (User student : chosen) {
                enrollments.add(new Enrollment(
                        student,
                        course,
                        EnrollmentStatus.ACTIVE
                ));
            }
        }

        // ----------------------------
        // 4) Submissions: EXACT submissionsPerAssignment per assignment
        // only from students enrolled in that assignment's course
        // ----------------------------
        for (Assignment assignment : assignments) {
            Course course = assignment.getLesson().getCourse();
            List<User> enrolled = enrolledStudentsByCourse.get(course);

            // Defensive (should never happen)
            if (enrolled == null || enrolled.size() < plan.submissionsPerAssignment()) {
                throw new IllegalStateException("Enrollment mapping missing or too small for course");
            }

            List<User> submitters = pickUnique(enrolled, plan.submissionsPerAssignment(), rnd);

            for (User student : submitters) {
                // submitted_at near due date (some before, some after)
                int dayOffset = rnd.nextInt(7) - 3; // [-3..+3]
                OffsetDateTime submittedAt = assignment.getDueDate() != null
                        ? assignment.getDueDate().plusDays(dayOffset)
                        : now.minusDays(rnd.nextInt(10));

                // graded consistency check: either both null or both set
                boolean graded = rnd.nextBoolean();
                Integer points = null;
                OffsetDateTime gradedAt = null;

                if (graded) {
                    points = rnd.nextInt(101); // 0..100
                    gradedAt = submittedAt.plusDays(1);
                }

                submissions.add(new Submission(
                        assignment,
                        student,
                        submittedAt,
                        points,
                        gradedAt
                ));
            }
        }

        return new SeedData(users, courses, lessons, assignments, enrollments, submissions);
    }

    private static <T> List<T> pickUnique(List<T> source, int count, Random rnd) {
        if (count < 0) throw new IllegalArgumentException("count < 0");
        if (count > source.size()) throw new IllegalArgumentException("count > source size");

        // deterministic shuffle copy
        List<T> copy = new ArrayList<>(source);
        Collections.shuffle(copy, rnd);
        return copy.subList(0, count);
    }
}
