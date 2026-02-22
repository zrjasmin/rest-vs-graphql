package com.ba.api_standard.persistence.adapter;

import com.ba.api_standard.persistence.jpa.EnrollmentQueryJpaRepository;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class EnrollmentQueryRepositoryJpaAdapter implements EnrollmentQueryRepository {

    private final EnrollmentQueryJpaRepository jpa;

    public EnrollmentQueryRepositoryJpaAdapter(EnrollmentQueryJpaRepository jpa) {
        this.jpa = jpa;
    }


    @Override
    public Optional<EnrollmentStatus> findStatusByUserAndCourse(long studentId, long courseId) {
        return jpa.findStatusByUserAndCourse(studentId, courseId);
    }

    @Override
    public Map<Long, Integer> countEnrollmentsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        return jpa.countEnrollmentsByCourseIdsRaw(courseIds).stream()
                .collect(Collectors.toMap(
                        r -> (Long) r[0],
                        r -> ((Number) r[1]).intValue()
                ));
    }

    @Override
    public Map<Long, StatusCount> countActiveCompletedByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        return jpa.countActiveCompletedByCourseIdsRaw(courseIds).stream()
                .collect(Collectors.toMap(
                        r -> (Long) r[0],
                        r -> new StatusCount(
                                r[1] == null ? 0 : ((Number) r[1]).intValue(),
                                r[2] == null ? 0 : ((Number) r[2]).intValue()
                        )
                ));
    }


}
