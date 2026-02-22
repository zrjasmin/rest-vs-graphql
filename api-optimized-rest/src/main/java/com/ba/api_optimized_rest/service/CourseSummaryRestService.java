package com.ba.api_optimized_rest.service;

import com.ba.api_optimized_rest.dto.CourseSummaryResponse;
import com.ba.core.repository.jpa.CourseRepository;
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
public class CourseSummaryRestService {

    private final CourseRepository courseRepository;

    private final EnrollmentQueryRepository enrollmentQueryRepository;
    private final AssignmentQueryRepository assignmentQueryRepository;
    private final SubmissionQueryRepository submissionQueryRepository;


    public CourseSummaryResponse getSummary(long instructorId) {


        var courses = courseRepository.findByInstructor_Id(instructorId);

        var courseIds = courses.stream().map(c -> c.getId()).toList();
        if (courseIds.isEmpty()) {
            return new CourseSummaryResponse(instructorId, List.of());
        }

        var enrollmentCounts = enrollmentQueryRepository.countEnrollmentsByCourseIds(courseIds);
        var statusCounts = enrollmentQueryRepository.countActiveCompletedByCourseIds(courseIds);
        var assignmentCounts = assignmentQueryRepository.countAssignmentsByCourseIds(courseIds);
        var submissionCounts = submissionQueryRepository.countSubmissionsByCourseIds(courseIds);

        var courseDtos = courses.stream()
                .map(c -> {
                    var courseId = c.getId();
                    var sc = statusCounts.getOrDefault(
                            courseId,
                            new EnrollmentQueryRepository.StatusCount(0, 0)
                    );

                    return new CourseSummaryResponse.CourseDetailDto(
                            c.getId(),
                            c.getTitle(),
                            enrollmentCounts.getOrDefault(courseId, 0),
                            sc.active(),
                            sc.completed(),
                            assignmentCounts.getOrDefault(courseId, 0),
                            submissionCounts.getOrDefault(courseId, 0)

                    );
                }).toList();


        return new CourseSummaryResponse(
                instructorId,
                courseDtos
        );
    }
}
