package com.ba.api_optimized_graphql.persistence.optimized;

import com.ba.core.model.EnrollmentStatus;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Profile("optimized")
@RequiredArgsConstructor
public class EnrollmentQueryOptimizedAdapter implements EnrollmentQueryRepository {

    private final EntityManager em;

    @Override
    public Optional<EnrollmentStatus> findStatusByUserAndCourse(long studentId, long courseId) {
        // 1 small query, returns Optional<EnrollmentStatus>
        List<EnrollmentStatus> res = em.createQuery("""
                select e.enrollmentStatus
                from Enrollment e
                where e.student.id = :studentId
                  and e.course.id = :courseId
                """, EnrollmentStatus.class)
                .setParameter("studentId", studentId)
                .setParameter("courseId", courseId)
                .setMaxResults(1)
                .getResultList();

        return res.stream().findFirst();
    }

    @Override
    public Map<Long, Integer> countEnrollmentsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        var rows = em.createQuery("""
                select e.course.id, count(e.id)
                from Enrollment e
                where e.course.id in :courseIds
                group by e.course.id
                """, Object[].class)
                .setParameter("courseIds", courseIds)
                .getResultList();

        return rows.stream().collect(Collectors.toMap(
                r -> (Long) r[0],
                r -> ((Long) r[1]).intValue()
        ));
    }

    @Override
    public Map<Long, StatusCount> countActiveCompletedByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        record Row(Long courseId, Long active, Long completed) {}

        var rows = em.createQuery("""
                select e.course.id,
                       sum(case when e.enrollmentStatus = :active then 1 else 0 end),
                       sum(case when e.enrollmentStatus = :completed then 1 else 0 end)
                from Enrollment e
                where e.course.id in :courseIds
                group by e.course.id
                """, Object[].class)
                .setParameter("courseIds", courseIds)
                .setParameter("active", EnrollmentStatus.ACTIVE)
                .setParameter("completed", EnrollmentStatus.COMPLETED)
                .getResultList();

        return rows.stream().collect(Collectors.toMap(
                r -> (Long) r[0],
                r -> new StatusCount(
                        r[1] == null ? 0 : ((Long) r[1]).intValue(),
                        r[2] == null ? 0 : ((Long) r[2]).intValue()
                )
        ));
    }
}