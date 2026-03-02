package com.ba.api_optimized_rest.persistence.optimized;

import com.ba.core.model.Assignment;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.result.OpenTaskCounts;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Profile("optimized")
@RequiredArgsConstructor
public class AssignmentQueryOptimizedAdapter implements AssignmentQueryRepository {


    private final EntityManager em;

    @Override
    public Map<Long, Integer> countAssignmentsByLessonIds(List<Long> lessonIds) {
        if (lessonIds == null || lessonIds.isEmpty()) return Map.of();

        var rows = em.createQuery("""
            select a.lesson.id, count(a.id)
            from Assignment a
            where a.lesson.id in :lessonIds
            group by a.lesson.id
        """, Object[].class)
                .setParameter("lessonIds", lessonIds)
                .getResultList();

        return rows.stream().collect(Collectors.toMap(
                r -> (Long) r[0],
                r -> ((Long) r[1]).intValue()
        ));
    }



    @Override
    public Map<Long, Integer> countAssignmentsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        var rows = em.createQuery("""
            select a.lesson.course.id, count(a.id)
            from Assignment a
            where a.lesson.course.id in :courseIds
            group by a.lesson.course.id
        """, Object[].class)
                .setParameter("courseIds", courseIds)
                .getResultList();

        return rows.stream().collect(Collectors.toMap(
                r -> (Long) r[0],
                r -> ((Long) r[1]).intValue()
        ));
    }

    @Override
    public Double averagePointsForAssignment(long assignmentId) {
        return em.createQuery("""
            select avg(s.points)
            from Submission s
            where s.assignment.id = :assignmentId
        """, Double.class)
                .setParameter("assignmentId", assignmentId)
                .getSingleResult();
    }

    @Override
    public OpenTaskCounts countOpenUpcomingAndOverdue(long studentId, List<Long> courseIds, OffsetDateTime now) {
        if (courseIds == null || courseIds.isEmpty()) return new OpenTaskCounts(0L, 0L);

        Long upcoming = em.createQuery("""
            select count(a.id)
            from Assignment a
            where a.lesson.course.id in :courseIds
              and a.dueDate > :now
              and not exists (
                select 1
                from Submission s
                where s.assignment.id = a.id
                  and s.student.id = :studentId
              )
        """, Long.class)
                .setParameter("courseIds", courseIds)
                .setParameter("now", now)
                .setParameter("studentId", studentId)
                .getSingleResult();

        Long overdue = em.createQuery("""
            select count(a.id)
            from Assignment a
            where a.lesson.course.id in :courseIds
              and a.dueDate < :now
              and not exists (
                select 1
                from Submission s
                where s.assignment.id = a.id
                  and s.student.id = :studentId
              )
        """, Long.class)
                .setParameter("courseIds", courseIds)
                .setParameter("now", now)
                .setParameter("studentId", studentId)
                .getSingleResult();

        return new OpenTaskCounts(upcoming, overdue);
    }

    @Override
    public Optional<Assignment> findNextAssignmentByLessonIds(
            Collection<Long> lessonIds,
            OffsetDateTime now
    ) {
        if (lessonIds == null || lessonIds.isEmpty()) return Optional.empty();

        return em.createQuery("""
                        select a
                        from Assignment a
                        where a.lesson.id in :lessonIds
                          and a.dueDate is not null
                          and a.dueDate >= :now
                        order by a.dueDate asc, a.id asc
                        """, Assignment.class)
                .setParameter("lessonIds", lessonIds)
                .setParameter("now", now)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

}