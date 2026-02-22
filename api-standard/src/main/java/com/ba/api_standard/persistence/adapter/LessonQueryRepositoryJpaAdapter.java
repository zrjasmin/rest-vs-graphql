package com.ba.api_standard.persistence.adapter;

import com.ba.api_standard.persistence.jpa.LessonQueryJpaRepository;
import com.ba.core.repository.query.LessonQueryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LessonQueryRepositoryJpaAdapter implements  LessonQueryRepository {

    private final LessonQueryJpaRepository jpa;

    public LessonQueryRepositoryJpaAdapter(LessonQueryJpaRepository jpa) {
        this.jpa = jpa;
    }


    @Override
    public Map<Long, Integer> countLessonsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        return jpa.countLessonsByCourseIdsRaw(courseIds).stream()
                .collect(Collectors.toMap(
                        r -> (Long) r[0],
                        r -> ((Number) r[1]).intValue()
                ));
    }
}
