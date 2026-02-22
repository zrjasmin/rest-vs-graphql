package com.ba.core.repository.query;

import java.util.List;
import java.util.Map;

public interface SubmissionQueryRepository {

    Double avgPointsByAssignmentId(long assignmentId);

    long countSubmittedByUserAndCourse(long studentId, long courseId);

    Map<Long, Integer> countSubmissionsByCourseIds(List<Long> courseIds);
}
