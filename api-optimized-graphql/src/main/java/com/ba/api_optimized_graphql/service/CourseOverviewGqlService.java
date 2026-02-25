package com.ba.api_optimized_graphql.service;

import com.ba.core.exception.NotFoundException;
import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Profile("naive")
public class CourseOverviewGqlService {

    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepository;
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
}
