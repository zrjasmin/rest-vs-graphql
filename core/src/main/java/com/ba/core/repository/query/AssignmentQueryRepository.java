package com.ba.core.repository.query;

import com.ba.core.model.Assignment;
import com.ba.core.repository.result.OpenTaskCounts;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AssignmentQueryRepository {

    Optional<Assignment> findNextAssignmentByLessonIds(Collection<Long> lessonIds, OffsetDateTime now);

    Map<Long, Integer> countAssignmentsByLessonIds(List<Long> lessonIds);

    Map<Long, Integer> countAssignmentsByCourseIds(List<Long> courseIds);

    Double averagePointsForAssignment(long assignmentId);

    OpenTaskCounts countOpenUpcomingAndOverdue(long studentId, List<Long> courseIds, OffsetDateTime now);

}
