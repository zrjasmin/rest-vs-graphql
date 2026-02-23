package com.ba.api_optimized_graphql.dataloader;

import com.ba.api_optimized_graphql.service.CourseOverviewGqlService;
import com.ba.core.model.Lesson;
import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.execution.DataLoaderRegistrar;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Configuration
@Profile("optimized")
@RequiredArgsConstructor
public class CourseOverviewLoadersConfig {

    public static final String LESSONS_BY_COURSE_ID = "lessonsByCourseId";

    private final CourseOverviewGqlService service;

    @Bean
    public DataLoaderRegistrar courseOverviewLoaders() {
        return (registry, context) -> {

            DataLoader<Long, List<Lesson>> loader =
                    DataLoader.newMappedDataLoader((courseIds, env) ->
                            CompletableFuture.supplyAsync(() -> {
                                Map<Long, List<Lesson>> result = new HashMap<>();
                                for (Long courseId : courseIds) {
                                    result.put(courseId, service.getLessons(courseId));
                                }
                                return result;
                            })
                    );

            registry.register(LESSONS_BY_COURSE_ID, loader);
        };
    }
}