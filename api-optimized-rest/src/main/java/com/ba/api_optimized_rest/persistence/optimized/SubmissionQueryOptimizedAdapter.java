package com.ba.api_optimized_rest.persistence.optimized;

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
        return em.createQuery("""
            select avg(s.pointsAwarded)
            from Submission s
            where s.assignment.id = :assignmentId
        """, Double.class)
                .setParameter("assignmentId", assignmentId)
                .getSingleResult();
    }

    @Override
    public long countSubmittedByUserAndCourse(long studentId, long courseId) {
        // Count aller Submissions des Studenten in einem Course (über Assignment -> Lesson -> Course)
        return em.createQuery("""
            select count(s.id)
            from Submission s
            where s.student.id = :studentId
              and s.assignment.lesson.course.id = :courseId
        """, Long.class)
                .setParameter("studentId", studentId)
                .setParameter("courseId", courseId)
                .getSingleResult();
    }

    @Override
    public Map<Long, Integer> countSubmissionsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        var rows = em.createQuery("""
            select s.assignment.lesson.course.id, count(s.id)
            from Submission s
            where s.assignment.lesson.course.id in :courseIds
            group by s.assignment.lesson.course.id
        """, Object[].class)
                .setParameter("courseIds", courseIds)
                .getResultList();

        return rows.stream().collect(Collectors.toMap(
                r -> (Long) r[0],
                r -> ((Long) r[1]).intValue()
        ));
    }
}