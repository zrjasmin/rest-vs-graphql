package com.ba.core.repository.query;

import com.ba.core.repository.result.OpenTaskCounts;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public interface AssignmentQueryRepository {

    Map<Long, Integer> countAssignmentsByLessonIds(List<Long> lessonIds);

    Map<Long, Integer> countAssignmentsByCourseIds(List<Long> courseIds);

    Double averagePointsForAssignment(long assignmentId);

    OpenTaskCounts countOpenUpcomingAndOverdue(long studentId, List<Long> courseIds, OffsetDateTime now);

}
