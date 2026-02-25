package com.ba.api_optimized_graphql.resolver.field;

import com.ba.api_optimized_graphql.model.*;
import com.ba.api_optimized_graphql.service.CourseSummaryGqlOptimizedService;
import com.ba.core.model.Course;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
@Profile("optimized")
@RequiredArgsConstructor
public class CourseSummaryFieldResolverOptimized {

    private final CourseSummaryGqlOptimizedService service;

    @BatchMapping(typeName = "InstructorCourseSummary", field = "courses")
    public Map<InstructorCourseSummaryRef, List<Course>> courses(List<InstructorCourseSummaryRef> refs) {
        return service.getCoursesByRefs(refs);
    }

    @BatchMapping(typeName = "InstructorCourseSummary", field = "enrollmentCountsByCourse")
    public Map<InstructorCourseSummaryRef, List<CourseCountModel>> enrollmentCountsByCourse(List<InstructorCourseSummaryRef> refs) {
        return service.getEnrollmentCountsByCourseByRefs(refs);
    }

    @BatchMapping(typeName = "InstructorCourseSummary", field = "statusCountsByCourse")
    public Map<InstructorCourseSummaryRef, List<CourseStatusCountModel>> statusCountsByCourse(List<InstructorCourseSummaryRef> refs) {
        return service.getStatusCountsByCourseByRefs(refs);
    }

    @BatchMapping(typeName = "InstructorCourseSummary", field = "assignmentCountsByCourse")
    public Map<InstructorCourseSummaryRef, List<CourseCountModel>> assignmentCountsByCourse(List<InstructorCourseSummaryRef> refs) {
        return service.getAssignmentCountsByCourseByRefs(refs);
    }

    @BatchMapping(typeName = "InstructorCourseSummary", field = "submissionCountsByCourse")
    public Map<InstructorCourseSummaryRef, List<CourseCountModel>> submissionCountsByCourse(List<InstructorCourseSummaryRef> refs) {
        return service.getSubmissionCountsByCourseByRefs(refs);
    }
}