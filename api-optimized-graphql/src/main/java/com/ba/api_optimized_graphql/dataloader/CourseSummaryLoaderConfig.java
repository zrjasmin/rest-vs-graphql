package com.ba.api_optimized_graphql.dataloader;

import com.ba.core.model.Course;
import com.ba.core.repository.jpa.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.execution.DataLoaderRegistrar;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Configuration
@Profile("optimized")
@RequiredArgsConstructor
public class CourseSummaryLoaderConfig {

    public static final String COURSES_BY_INSTRUCTOR_ID = "coursesByInstructorId";

    private final CourseRepository courseRepo;

    @Bean
    public DataLoaderRegistrar instructorSummaryLoaders() {
        // WICHTIG: (registry, context) -> ...  (2 Parameter)
        return (registry, context) -> {

            DataLoader<Long, List<Course>> coursesByInstructorId =
                    DataLoader.newMappedDataLoader((Set<Long> instructorIds, org.dataloader.BatchLoaderEnvironment env) ->
                            CompletableFuture.supplyAsync(() -> {
                                Map<Long, List<Course>> result = new HashMap<>();
                                for (Long instructorId : instructorIds) {
                                    result.put(instructorId, courseRepo.findByInstructor_Id(instructorId));
                                }
                                return result;
                            })
                    );

            registry.register(COURSES_BY_INSTRUCTOR_ID, coursesByInstructorId);
        };
    }
}