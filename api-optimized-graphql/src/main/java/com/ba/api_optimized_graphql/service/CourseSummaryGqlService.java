package com.ba.api_optimized_graphql.service;

import com.ba.core.model.Course;
import com.ba.core.model.Lesson;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Profile("naive")
public class CourseSummaryGqlService {

    private final CourseRepository courseRepo;
    private final EnrollmentQueryRepository enrollmentQuery;
    private final AssignmentQueryRepository assignmentQuery;
    private final SubmissionQueryRepository submissionQuery;

    public Map<Long, List<Course>> getCoursesByInstructorIds(List<Long> instructorIds) {
        List<Course> courses = courseRepo.findByInstructor_IdIn(instructorIds);

        return courses.stream()
                .collect(Collectors.groupingBy(c -> c.getInstructor().getId()));
    }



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