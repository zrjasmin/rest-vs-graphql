package com.ba.api_optimized_graphql.persistence.naive;

import com.ba.core.model.Enrollment;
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

    private final EnrollmentRepository enrollmentRepo;

    @Override
    public Optional<EnrollmentStatus> findStatusByUserAndCourse(long studentId, long courseId) {
        // adjust method name if your repo differs
        return enrollmentRepo.findByStudent_IdAndCourse_Id(studentId, courseId)
                .map(Enrollment::getStatus);
    }

    @Override
    public Map<Long, Integer> countEnrollmentsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        Map<Long, Integer> result = new HashMap<>();
        for (Long courseId : courseIds) {
            int count = enrollmentRepo.findByCourse_Id(courseId).size();
            result.put(courseId, count);
        }
        return result;
    }

    @Override
    public Map<Long, StatusCount> countActiveCompletedByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        Map<Long, StatusCount> result = new HashMap<>();
        for (Long courseId : courseIds) {
            // naive: load all enrollments for the course, count in Java
            List<Enrollment> enrollments = enrollmentRepo.findByCourse_Id(courseId);

            int active = 0;
            int completed = 0;

            for (Enrollment e : enrollments) {
                EnrollmentStatus st = e.getStatus();
                if (st == EnrollmentStatus.ACTIVE) active++;
                else if (st == EnrollmentStatus.COMPLETED) completed++;
            }

            result.put(courseId, new StatusCount(active, completed));
        }
        return result;
    }
}
