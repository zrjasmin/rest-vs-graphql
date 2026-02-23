package com.ba.api_optimized_graphql.persistence.optimized;

import com.ba.core.repository.query.LessonQueryRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@Profile("optimized")
@RequiredArgsConstructor
public class LessonQueryOptimizedAdapter implements LessonQueryRepository {

    private final EntityManager em;

    @Override
    public Map<Long, Integer> countLessonsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        var rows = em.createQuery("""
                select l.course.id, count(l.id)
                from Lesson l
                where l.course.id in :courseIds
                group by l.course.id
                """, Object[].class)
                .setParameter("courseIds", courseIds)
                .getResultList();

        return rows.stream().collect(Collectors.toMap(
                r -> (Long) r[0],
                r -> ((Long) r[1]).intValue()
        ));
    }
}