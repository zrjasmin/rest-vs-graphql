package com.ba.api_standard.persistence.adapter;

import com.ba.api_standard.persistence.jpa.AssignmentQueryJpaRepository;
import com.ba.core.model.Assignment;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.result.OpenTaskCounts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssignmentQueryRepositoryJpaAdapter implements AssignmentQueryRepository {

    private final AssignmentQueryJpaRepository jpa;


    @Override
    public Map<Long, Integer> countAssignmentsByLessonIds(List<Long> lessonIds) {
        if (lessonIds == null || lessonIds.isEmpty()) return Map.of();

        return jpa.countAssignmentsByLessonIdsRaw(lessonIds).stream()
                .collect(Collectors.toMap(
                        r -> (Long) r[0],
                        r -> ((Number) r[1]).intValue()
                ));
    }

    @Override
    public Map<Long, Integer> countAssignmentsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        return jpa.countAssignmentsByCourseIdsRaw(courseIds).stream()
                .collect(Collectors.toMap(
                        r -> (Long) r[0],
                        r -> ((Number) r[1]).intValue()
                ));
    }

    @Override
    public Double averagePointsForAssignment(long assignmentId) {
        // kann null sein wenn keine submissions existieren
        return jpa.averagePointsForAssignment(assignmentId);
        // oder: return Optional.ofNullable(...).orElse(0.0);
    }

    @Override
    public OpenTaskCounts countOpenUpcomingAndOverdue(
            long studentId,
            List<Long> courseIds,
            OffsetDateTime now
    ) {

        List<Object[]> rows =
                jpa.countOpenUpcomingAndOverdueRaw(studentId, courseIds, now);

        if (rows == null || rows.isEmpty()) {
            return new OpenTaskCounts(0L, 0L);
        }

        Object[] row = rows.get(0);

        long upcoming = row[0] == null ? 0L : ((Number) row[0]).longValue();
        long overdue  = row[1] == null ? 0L : ((Number) row[1]).longValue();

        return new OpenTaskCounts(upcoming, overdue);
    }

    @Override
    public Optional<Assignment> findNextAssignmentByLessonIds(
            Collection<Long> lessonIds,
            OffsetDateTime now
    ) {
        if (lessonIds == null || lessonIds.isEmpty()) return Optional.empty();

        return jpa.findNextAssignmentByLessonIdsRaw(
                List.copyOf(lessonIds),
                now
        ).stream().findFirst();
    }




}
