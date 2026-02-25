//package com.ba.api_optimized_graphql.dataloader;
//
//import com.ba.api_optimized_graphql.service.CourseSummaryGqlService;
//import com.ba.core.model.Course;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.graphql.execution.BatchLoaderEnvironment;
//import org.springframework.graphql.execution.BatchLoaderRegistry;
//import reactor.core.publisher.Mono;
//import reactor.core.scheduler.Schedulers;
//
//import java.util.*;
//
//@Configuration
//public class CourseSummaryLoaderConfig {
//
//    public static final String LOADER = "coursesByInstructor";
//
//    private final CourseSummaryGqlService service;
//
//    public CourseSummaryLoaderConfig(CourseSummaryGqlService service) {
//        this.service = service;
//    }
//
//    @Bean
//    BatchLoaderRegistry registerCourseSummaryLoaders(BatchLoaderRegistry registry) {
//
//        registry
//                .<Long, List<Course>>forName(LOADER)   // <<< HIER ist der Fix
//                .registerMappedBatchLoader((Set<Long> instructorIds, GraphQLContext context) ->
//                        Mono.fromCallable(() -> {
//
//                                    List<Long> ids = new ArrayList<>(instructorIds);
//
//                                    Map<Long, List<Course>> map =
//                                            service.getCoursesByInstructorIds(ids);
//
//                                    ids.forEach(id -> map.putIfAbsent(id, List.of()));
//                                    return map;
//                                })
//                                .subscribeOn(Schedulers.boundedElastic())
//                );
//
//        return registry;
//    }
//}