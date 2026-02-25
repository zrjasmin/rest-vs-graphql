package com.ba.api_optimized_graphql.persistence.optimized;

import com.ba.core.repository.query.SubmissionQueryRepository;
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
public class SubmissionQueryOptimizedAdapter implements SubmissionQueryRepository {

    private final EntityManager em;

    @Override
    public Double avgPointsByAssignmentId(long assignmentId) {
        // AVG ignoriert null standardmäßig (trotzdem filtern wir sauber)
        return em.createQuery("""
            select avg(s.pointsAwarded)
            from Submission s
            where s.assignment.id = :assignmentId
              and s.pointsAwarded is not null
        """, Double.class)
                .setParameter("assignmentId", assignmentId)
                .getSingleResult();
    }

    @Override
    public long countSubmittedByUserAndCourse(long studentId, long courseId) {
        // zählt "wie viele Assignments im Course vom Studenten mindestens eine Submission haben"
        // DISTINCT, falls pro Assignment mehrere Submissions möglich sind
        Long res = em.createQuery("""
            select count(distinct s.assignment.id)
            from Submission s
            join s.assignment a
            join a.lesson l
            join l.course c
            where c.id = :courseId
              and s.student.id = :studentId
        """, Long.class)
                .setParameter("courseId", courseId)
                .setParameter("studentId", studentId)
                .getSingleResult();

        return res == null ? 0L : res;
    }

    @Override
    public Map<Long, Integer> countSubmissionsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        var rows = em.createQuery("""
            select c.id, count(s.id)
            from Submission s
            join s.assignment a
            join a.lesson l
            join l.course c
            where c.id in :courseIds
            group by c.id
        """, Object[].class)
                .setParameter("courseIds", courseIds)
                .getResultList();

        return rows.stream().collect(Collectors.toMap(
                r -> (Long) r[0],
                r -> ((Long) r[1]).intValue()
        ));
    }
}