package com.ba.api_optimized_graphql.persistence.naive;

import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.LessonQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@Profile("naive")
@RequiredArgsConstructor
public class LessonQueryNaiveAdapter implements LessonQueryRepository {

    private final LessonRepository lessonRepo;

    @Override
    public Map<Long, Integer> countLessonsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        Map<Long, Integer> result = new HashMap<>();

        for (Long courseId : courseIds) {
            int count = lessonRepo.findByCourse_IdOrderByPositionAsc(courseId).size();
            result.put(courseId, count);
        }

        return result;
    }
}