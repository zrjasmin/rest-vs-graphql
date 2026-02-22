package com.ba.api_standard.testcase;


import com.ba.core.model.Course;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InstructorCourseSummaryTestCase {
    private final CourseRepository courseRepository;
    private final EnrollmentQueryRepository enrollmentQueryRepository;
    private final AssignmentQueryRepository assignmentQueryRepository;
    private final SubmissionQueryRepository submissionQueryRepository;

    public InstructorCourseSummaryTestCase(
            CourseRepository courseRepository,
            EnrollmentQueryRepository enrollmentQueryRepository,
            AssignmentQueryRepository assignmentQueryRepository,
            SubmissionQueryRepository submissionQueryRepository
    ) {
        this.courseRepository = courseRepository;
        this.enrollmentQueryRepository = enrollmentQueryRepository;
        this.assignmentQueryRepository = assignmentQueryRepository;
        this.submissionQueryRepository = submissionQueryRepository;
    }

    public InstructorCourseSummaryResult getSummary(long instructorId) {

        List<Course> courses = courseRepository.findByInstructor_Id(instructorId); // projection: id+title
        if (courses.isEmpty()) {
            return new InstructorCourseSummaryResult(
                    instructorId,
                    List.of(),
                    java.util.Map.of(),
                    java.util.Map.of(),
                    java.util.Map.of(),
                    java.util.Map.of()
            );
        }

        List<Long> courseIds =
                courses.stream()
                        .map(Course::getId)
                        .toList();

        Map<Long, Integer> enrollmentCounts =
                enrollmentQueryRepository.countEnrollmentsByCourseIds(courseIds);


        Map<Long, InstructorCourseSummaryResult.StatusCount> statusCounts =
                enrollmentQueryRepository.countActiveCompletedByCourseIds(courseIds)
                        .entrySet()
                        .stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                e -> new InstructorCourseSummaryResult.StatusCount(
                                        e.getValue().active(),
                                        e.getValue().completed()
                                )
                        ));

        Map<Long, Integer> assignmentCounts =
                assignmentQueryRepository.countAssignmentsByCourseIds(courseIds);


        Map<Long, Integer> submissionCounts =
                submissionQueryRepository.countSubmissionsByCourseIds(courseIds);


        return new InstructorCourseSummaryResult(
                instructorId,
                courses,
                enrollmentCounts,
                statusCounts,
                assignmentCounts,
                submissionCounts
        );
    }
}
