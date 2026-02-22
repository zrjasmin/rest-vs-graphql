package com.ba.core.repository.query;

import com.ba.core.model.EnrollmentStatus;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EnrollmentQueryRepository {

    Optional<EnrollmentStatus> findStatusByUserAndCourse(long studentId, long courseId);

    Map<Long, Integer> countEnrollmentsByCourseIds(List<Long> courseIds);

    Map<Long, StatusCount> countActiveCompletedByCourseIds(List<Long> courseIds);

    record StatusCount(int active, int completed) {}
}
