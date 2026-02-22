package com.ba.api_optimized_rest.persistence.naive;

import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.LessonQueryRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@Profile("naive")
@RequiredArgsConstructor
public class LessonQueryNaiveAdapter implements LessonQueryRepository {

    private final EntityManager em;

    private final LessonRepository lessonRepository;

    @Override
    public Map<Long, Integer> countLessonsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        Map<Long, Integer> result = new HashMap<>();

        // N+1: pro Course ein Query
        for (Long courseId : courseIds) {
            int count = lessonRepository
                    .findByCourse_IdOrderByPositionAsc(courseId)
                    .size();

            result.put(courseId, count);
        }

        return result;
    }
}