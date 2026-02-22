package com.ba.api_optimized_rest.service;


import com.ba.api_optimized_rest.dto.CourseOverviewResponse;
import com.ba.core.model.Course;
import com.ba.core.model.Lesson;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.EnrollmentRepository;
import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CourseOverviewRestService {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;

    private final EnrollmentQueryRepository enrollmentQueryRepository;
    private final AssignmentQueryRepository assignmentQueryRepository;
    private final SubmissionQueryRepository submissionQueryRepository;

    public CourseOverviewResponse getCourseOverview(long studentId, long courseId) {

        Course course = courseRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        var instructor = new CourseOverviewResponse.InstructorDto(
                course.getInstructor().getId(),
                course.getInstructor().getName(),
                course.getInstructor().getEmail()
        );

        var status = enrollmentQueryRepository.findStatusByUserAndCourse(studentId, courseId)
                .map(Enum::name)
                .orElse("NONE");

        var lessons = lessonRepository.findByCourse_IdOrderByPositionAsc(courseId);
        var lessonIds = lessons.stream().map(l -> l.getId()).toList();

        var assignmentCounts  = assignmentQueryRepository.countAssignmentsByLessonIds(lessonIds);

        var submitted = submissionQueryRepository.countSubmittedByUserAndCourse(studentId, courseId);

        var totalAssignments  = assignmentQueryRepository.countAssignmentsByCourseIds(List.of(courseId))
                .getOrDefault(courseId, 0);

        int progress = totalAssignments == 0
                ? 0
                : (int) ((submitted * 100) / totalAssignments);


        return new CourseOverviewResponse(
                courseId,
                course.getTitle(),
                course.getDescription(),
                instructor,
                status,
                new CourseOverviewResponse.ProgressDto(submitted, totalAssignments,progress),
                lessons.stream().map(l-> new CourseOverviewResponse.LessonDto(
                        l.getId(),
                        l.getTitle(),
                        l.getPosition(),
                        assignmentCounts.getOrDefault(l.getId(), 0)

                )).toList()
        );
    }

}
