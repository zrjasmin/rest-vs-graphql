package com.ba.api_optimized_graphql.resolver.field;

import com.ba.api_optimized_graphql.dataloader.CourseSummaryLoaderConfig;
import com.ba.api_optimized_graphql.model.*;
import com.ba.api_optimized_graphql.service.CourseOverviewGqlService;
import com.ba.api_optimized_graphql.service.CourseSummaryGqlService;
import com.ba.core.model.Course;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoader;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Controller
@Profile("optimized")
@RequiredArgsConstructor
public class CourseSummaryFieldResolverOptimized {

    private final CourseSummaryGqlService service;

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "instructorId")
    public long instructorId(InstructorCourseSummaryRef ref) {
        return ref.instructorId();
    }
    @SchemaMapping(typeName = "InstructorCourseSummary", field = "courses")
    public CompletableFuture<List<Course>> courses(InstructorCourseSummaryRef ref, DataFetchingEnvironment env) {
        DataLoader<Long, List<Course>> loader = env.getDataLoader(CourseSummaryLoaderConfig.COURSES_BY_INSTRUCTOR_ID);
        return loader.load(ref.instructorId());
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "enrollmentCountsByCourse")
    public CompletableFuture<List<CourseCountModel>> enrollmentCountsByCourse(InstructorCourseSummaryRef ref, DataFetchingEnvironment env) {
        return courses(ref, env).thenApply(courses -> {
            List<Long> courseIds = courses.stream().map(Course::getId).toList();


            return
            service.getEnrollmentCountsByCourseIds(courseIds).entrySet().stream()
                    .map(e -> new CourseCountModel(e.getKey(), e.getValue()))
                    .toList();
        });
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "statusCountsByCourse")
    public CompletableFuture<List<CourseStatusCountModel>> statusCountsByCourse(InstructorCourseSummaryRef ref, DataFetchingEnvironment env) {
        return courses(ref, env).thenApply(courses -> {
            List<Long> courseIds = courses.stream().map(Course::getId).toList();

            return service.getStatusCountsByCourseIds(courseIds).entrySet().stream()
                    .map(e -> new CourseStatusCountModel(
                            e.getKey(),
                            new StatusCountModel(e.getValue().active(), e.getValue().completed())
                    ))
                    .toList();
        });
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "assignmentCountsByCourse")
    public CompletableFuture<List<CourseCountModel>> assignmentCountsByCourse(InstructorCourseSummaryRef ref, DataFetchingEnvironment env) {
        return courses(ref, env).thenApply(courses -> {
            List<Long> courseIds = courses.stream().map(Course::getId).toList();

            return service.getAssignmentCountsByCourseIds(courseIds).entrySet().stream()
                    .map(e -> new CourseCountModel(e.getKey(), e.getValue()))
                    .toList();
        });
    }

    @SchemaMapping(typeName = "InstructorCourseSummary", field = "submissionCountsByCourse")
    public CompletableFuture<List<CourseCountModel>> submissionCountsByCourse(InstructorCourseSummaryRef ref, DataFetchingEnvironment env) {
        return courses(ref, env).thenApply(courses -> {
            List<Long> courseIds = courses.stream().map(Course::getId).toList();

            return service.getSubmissionCountsByCourseIds(courseIds).entrySet().stream()
                    .map(e -> new CourseCountModel(e.getKey(), e.getValue()))
                    .toList();
        });
    }
}