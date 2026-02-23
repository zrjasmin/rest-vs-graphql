package com.ba.api_optimized_graphql.service;

import com.ba.core.model.Course;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseSummaryGqlService {

    private final CourseRepository courseRepo;
    private final EnrollmentQueryRepository enrollmentQuery;
    private final AssignmentQueryRepository assignmentQuery;
    private final SubmissionQueryRepository submissionQuery;

    public List<Course> getCourses(long instructorId) {
        return courseRepo.findByInstructor_Id(instructorId);
    }



    public Map<Long, Integer> getEnrollmentCountsByCourseIds(List<Long> courseIds) {
        return enrollmentQuery.countEnrollmentsByCourseIds(courseIds);
    }

    public Map<Long, EnrollmentQueryRepository.StatusCount> getStatusCountsByCourseIds(List<Long> courseIds) {
        return enrollmentQuery.countActiveCompletedByCourseIds(courseIds);
    }

    public Map<Long, Integer> getAssignmentCountsByCourseIds(List<Long> courseIds) {
        return assignmentQuery.countAssignmentsByCourseIds(courseIds);
    }

    public Map<Long, Integer> getSubmissionCountsByCourseIds(List<Long> courseIds) {
        return submissionQuery.countSubmissionsByCourseIds(courseIds);
    }
}