package com.ba.api_optimized_graphql.service;

import com.ba.api_optimized_graphql.model.NextAssignmentModel;
import com.ba.core.exception.NotFoundException;
import com.ba.core.model.Assignment;
import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import com.ba.core.repository.jpa.AssignmentRepository;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Profile("naive")
public class CourseOverviewGqlService {

    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final EnrollmentQueryRepository enrollmentQueryRepository;

    private final AssignmentQueryRepository assignmentQueryRepository;
    private final SubmissionQueryRepository submissionQueryRepository;

    public Course getCourse(long courseId) {
        return courseRepo.findById(courseId).orElseThrow(()-> new NotFoundException("Course not found: " + courseId));
    }

    public EnrollmentStatus getEnrollmentStatus(long studentId, long courseId) {
        return enrollmentQueryRepository.findStatusByUserAndCourse(studentId, courseId).orElseThrow(()-> new NotFoundException("Enrollment not found"));
    }
    public List<Lesson> getLessons(long courseId) {
        return lessonRepository.findByCourse_IdOrderByPositionAsc(courseId);
    }

    public Map<Long, Integer> getAssignmentCountsByLessonIds(List<Long> lessonIds) {
        return assignmentQueryRepository.countAssignmentsByLessonIds(lessonIds);
    }

    public int getSubmittedCount(long studentId, long courseId) {
        return (int) submissionQueryRepository.countSubmittedByUserAndCourse(studentId, courseId);
    }

    public int getTotalAssignmentsCount(long courseId) {
        return assignmentQueryRepository.countAssignmentsByCourseIds(List.of(courseId))
                .getOrDefault(courseId, 0);
    }

    public NextAssignmentModel getNextAssignment(long courseId) {

        // 1) Lessons holen
        var lessons = lessonRepository.findByCourse_IdOrderByPositionAsc(courseId);
        if (lessons.isEmpty()) return null;

        // 2) lessonIds
        var lessonIds = lessons.stream()
                .map(Lesson::getId)
                .toList();

        // 3) Assignments laden (naiv)
        var assignments = assignmentRepository.findByLesson_IdIn(lessonIds);

        var now = OffsetDateTime.now();

        // 4) nächstes Assignment bestimmen
        var next = assignments.stream()
                .filter(a -> a.getDueDate() != null && !a.getDueDate().isBefore(now))
                .min(Comparator.comparing(Assignment::getDueDate).thenComparing(Assignment::getId))
                .orElse(null);

        // ✅ zuerst null-check
        if (next == null) return null;

        // 5) Mapping + daysLeft
        var due = next.getDueDate(); // ist durch Filter eigentlich != null, aber bleibt robust
        String dueStr = due == null ? null : due.toString();

        Integer daysLeft = null;
        if (due != null) {
            var d = ChronoUnit.DAYS.between(now.toLocalDate(), due.toLocalDate());
            daysLeft = (int) Math.max(0, d);
        }

        return new NextAssignmentModel(
                next.getId(),
                next.getTitle(),
                dueStr,
                daysLeft
        );
    }
}
