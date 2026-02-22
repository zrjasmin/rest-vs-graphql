package com.ba.api_optimized_rest.persistence.naive;

import com.ba.core.model.EnrollmentStatus;
import com.ba.core.repository.jpa.EnrollmentRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@Profile("naive")
@RequiredArgsConstructor
public class EnrollmentQueryNaiveAdapter implements EnrollmentQueryRepository {

    private final EnrollmentRepository enrollmentRepository;

    @Override
    public Optional<EnrollmentStatus> findStatusByUserAndCourse(long studentId, long courseId) {
        return enrollmentRepository.findByStudent_IdAndCourse_Id(studentId, courseId)
                .map(e -> e.getStatus());
    }

    @Override
    public Map<Long, Integer> countEnrollmentsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        // Naiv / N+1: pro courseId ein Query
        Map<Long, Integer> result = new HashMap<>();
        for (Long courseId : courseIds) {
            int count = enrollmentRepository.findByCourse_Id(courseId).size();
            result.put(courseId, count);
        }
        return result;
    }

    @Override
    public Map<Long, StatusCount> countActiveCompletedByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        // Naiv / N+1: pro courseId ein Query, dann in Java zählen
        Map<Long, StatusCount> result = new HashMap<>();

        for (Long courseId : courseIds) {
            int active = 0;
            int completed = 0;

            var enrollments = enrollmentRepository.findByCourse_Id(courseId);
            for (var e : enrollments) {
                if (e.getStatus() == EnrollmentStatus.ACTIVE) active++;
                if (e.getStatus() == EnrollmentStatus.COMPLETED) completed++;
            }

            result.put(courseId, new StatusCount(active, completed));
        }

        return result;
    }
}