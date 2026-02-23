package com.ba.api_optimized_graphql.resolver.field;

import com.ba.api_optimized_graphql.dataloader.CourseOverviewLoadersConfig;
import com.ba.api_optimized_graphql.model.CourseOverviewRef;
import com.ba.api_optimized_graphql.model.LessonCountModel;
import com.ba.api_optimized_graphql.model.ProgressModel;
import com.ba.api_optimized_graphql.service.CourseOverviewGqlService;
import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Controller
@Profile("optimized")
@RequiredArgsConstructor
public class CourseOverviewFieldResolverOptimized {

    private final CourseOverviewGqlService service;

    @SchemaMapping(typeName="CourseOverview", field="course")
    public Course course(CourseOverviewRef ref) {
        return service.getCourse(ref.courseId());
    }

    @SchemaMapping(typeName="CourseOverview", field="enrollmentStatus")
    public EnrollmentStatus enrollmentStatus(CourseOverviewRef ref) {
        return service.getEnrollmentStatus(ref.studentId(), ref.courseId());
    }

    @SchemaMapping(typeName="CourseOverview", field="lessons")
    public CompletableFuture<List<Lesson>> lessons(CourseOverviewRef ref, DataFetchingEnvironment env) {
        var loader = env.<Long, List<Lesson>>getDataLoader(CourseOverviewLoadersConfig.LESSONS_BY_COURSE_ID);
        return loader.load(ref.courseId());
    }

    @SchemaMapping(typeName="CourseOverview", field="assignmentCountsByLesson")
    public CompletableFuture<List<LessonCountModel>> assignmentCountsByLesson(CourseOverviewRef ref, DataFetchingEnvironment env) {
        var loader = env.<Long, List<Lesson>>getDataLoader(CourseOverviewLoadersConfig.LESSONS_BY_COURSE_ID);

        return loader.load(ref.courseId()).thenApply(lessons -> {
            List<Long> lessonIds = lessons.stream().map(Lesson::getId).toList();
            Map<Long, Integer> counts = service.getAssignmentCountsByLessonIds(lessonIds);

            return lessonIds.stream()
                    .map(id -> new LessonCountModel(id, counts.getOrDefault(id, 0)))
                    .toList();
        });
    }

    @SchemaMapping(typeName="CourseOverview", field="progress")
    public ProgressModel progress(CourseOverviewRef ref) {
        long submittedL = service.getSubmittedCount(ref.studentId(), ref.courseId());
        int total = service.getTotalAssignmentsCount(ref.courseId());

        int submitted = submittedL > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) submittedL;
        int pct = total == 0 ? 0 : (int) Math.round((submitted * 100.0) / total);

        return new ProgressModel(submitted, total, pct);
    }
}
