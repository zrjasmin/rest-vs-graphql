package com.ba.api_optimized_graphql.resolver.field;

import com.ba.api_optimized_graphql.model.CourseOverviewRef;
import com.ba.api_optimized_graphql.model.LessonCountModel;
import com.ba.api_optimized_graphql.model.NextAssignmentModel;
import com.ba.api_optimized_graphql.model.ProgressModel;
import com.ba.api_optimized_graphql.service.CourseOverviewGqlOptimizedService;
import com.ba.api_optimized_graphql.service.CourseOverviewGqlService;
import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
@Profile("optimized")
@RequiredArgsConstructor
public class CourseOverviewFieldResolverOptimized {

    private final CourseOverviewGqlOptimizedService service;

    @SchemaMapping(typeName="CourseOverview", field="course")
    public Course course(CourseOverviewRef ref) {
        return service.getCourse(ref.courseId());
    }

    @SchemaMapping(typeName="CourseOverview", field="enrollmentStatus")
    public EnrollmentStatus enrollmentStatus(CourseOverviewRef ref) {
        return service.getEnrollmentStatus(ref.studentId(), ref.courseId());
    }

    @BatchMapping(typeName = "CourseOverview", field = "lessons")
    public Map<CourseOverviewRef, List<Lesson>> lessons(List<CourseOverviewRef> refs) {
        return service.getLessonsByRefs(refs);
    }

    @BatchMapping(typeName = "CourseOverview", field = "assignmentCountsByLesson")
    public Map<CourseOverviewRef, List<LessonCountModel>> assignmentCountsByLesson(List<CourseOverviewRef> refs) {
        return service.getAssignmentCountsByLessonByRefs(refs);
    }

    @BatchMapping(typeName = "CourseOverview", field = "progress")
    public Map<CourseOverviewRef, ProgressModel> progress(List<CourseOverviewRef> refs) {
        return service.getProgressByRefs(refs);
    }

    @BatchMapping(typeName = "CourseOverview", field = "nextAssignment")
    public Map<CourseOverviewRef, NextAssignmentModel> nextAssignment(List<CourseOverviewRef> refs) {
        return service.getNextAssignmentByRefs(refs);
    }
}
