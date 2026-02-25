package com.ba.api_optimized_graphql.resolver.field;

import com.ba.api_optimized_graphql.model.*;
import com.ba.api_optimized_graphql.service.CourseOverviewGqlService;
import com.ba.api_optimized_graphql.service.CourseSummaryGqlService;
import com.ba.core.model.Course;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@Profile("naive")
@RequiredArgsConstructor
public class CourseSummaryFieldResolverNaive {

    private final CourseSummaryGqlService service;

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "instructorId")
    public long instructorId(InstructorCourseSummaryRef ref) {
        System.out.println("resolver instructorId called");
        return ref.instructorId();
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "courses")
    public List<Course> courses(InstructorCourseSummaryRef ref) {
        System.out.println("resolver courses called");
        return service.getCourses(ref.instructorId());
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "enrollmentCountsByCourse")
    public List<CourseCountModel> enrollmentCountsByCourse(InstructorCourseSummaryRef ref) {
        System.out.println("resolver enrollmentCountsByCourse called");
        var courseIds = service.getCourses(ref.instructorId()).stream().map(Course::getId).toList();

        return service.getEnrollmentCountsByCourseIds(courseIds).entrySet().stream().map(e -> new CourseCountModel(e.getKey(), e.getValue())).toList();
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "statusCountsByCourse")
    public List<CourseStatusCountModel> statusCountsByCourse(InstructorCourseSummaryRef ref) {
        System.out.println("resolver statusCountsByCourse called");
        var courseIds = service.getCourses(ref.instructorId()).stream().map(Course::getId).toList();

        return service.getStatusCountsByCourseIds(courseIds).entrySet().stream().map(e -> new CourseStatusCountModel(e.getKey(), new StatusCountModel(e.getValue().active(), e.getValue().completed()))).toList();
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "assignmentCountsByCourse")
    public List<CourseCountModel> assignmentCountsByCourse(InstructorCourseSummaryRef ref) {
        var courseIds = service.getCourses(ref.instructorId()).stream().map(Course::getId).toList();

        return service.getAssignmentCountsByCourseIds(courseIds).entrySet().stream().map(e -> new CourseCountModel(e.getKey(), e.getValue())).toList();
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "submissionCountsByCourse")
    public List<CourseCountModel> submissionCountsByCourse(InstructorCourseSummaryRef ref) {
        var courseIds = service.getCourses(ref.instructorId()).stream().map(Course::getId).toList();


        return service.getSubmissionCountsByCourseIds(courseIds).entrySet().stream().map(e -> new CourseCountModel(e.getKey(), e.getValue())).toList();
    }
}