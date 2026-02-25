//package com.ba.api_optimized_graphql.dataloader;
//
//import com.ba.api_optimized_graphql.service.CourseOverviewGqlService;
//import com.ba.core.model.Lesson;
//import jakarta.annotation.PostConstruct;
//import lombok.RequiredArgsConstructor;
//import org.dataloader.BatchLoaderEnvironment;
//import org.dataloader.DataLoader;
//import org.dataloader.MappedBatchLoaderWithContext;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Profile;
//import org.springframework.graphql.execution.BatchLoaderRegistry;
//import org.springframework.graphql.execution.DataLoaderRegistrar;
//import reactor.core.publisher.Mono;
//import reactor.core.scheduler.Schedulers;
//
//import java.util.*;
//import java.util.concurrent.CompletableFuture;
//
//@Configuration
//@Profile("optimized")
//@RequiredArgsConstructor
//public class CourseOverviewLoadersConfig {
//
//    public static final String LESSONS_BY_COURSE_ID = "lessonsByCourseId";
//    public static final String ASSIGNMENT_COUNTS_BY_LESSON_ID = "assignmentCountsByLessonId";
//
//    private final CourseOverviewGqlService service;
//
//    private final BatchLoaderRegistry registry;
//
//    @PostConstruct
//    void register() {
//        // 1) courseId -> lessons
//        registry.<Long, List<Lesson>>forName(LESSONS_BY_COURSE_ID)
//                .registerMappedBatchLoader((courseIds, env) ->
//                        Mono.fromCallable(() -> {
//                                    Map<Long, List<Lesson>> result = new HashMap<>();
//                                    for (Long courseId : courseIds) {
//                                        result.put(courseId, service.getLessons(courseId)); // JPA blocking
//                                    }
//                                    return result;
//                                })
//                                .subscribeOn(Schedulers.boundedElastic())
//                );
//
//        registry.<Long, Integer>forName(ASSIGNMENT_COUNTS_BY_LESSON_ID)
//                .registerMappedBatchLoader((lessonIds, env) ->
//                        Mono.fromCallable(() ->
//                                        service.getAssignmentCountsByLessonIds(new ArrayList<>(lessonIds)) // JPA blocking
//                                )
//                                .subscribeOn(Schedulers.boundedElastic())
//                );
//    }
//
//
//}