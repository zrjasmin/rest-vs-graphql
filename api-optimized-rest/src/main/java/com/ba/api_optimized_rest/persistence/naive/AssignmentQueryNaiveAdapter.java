package com.ba.api_optimized_rest.persistence.naive;

import com.ba.core.model.Assignment;
import com.ba.core.model.Submission;
import com.ba.core.repository.jpa.AssignmentRepository;
import com.ba.core.repository.jpa.SubmissionRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.result.OpenTaskCounts;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;
import java.util.*;


@Repository
@Profile("naive")
@RequiredArgsConstructor
public class AssignmentQueryNaiveAdapter implements AssignmentQueryRepository {

    private final AssignmentRepository assignmentRepo;
    private final SubmissionRepository submissionRepository;

    @Override
    public Map<Long, Integer> countAssignmentsByLessonIds(List<Long> lessonIds) {
        if(lessonIds == null || lessonIds.isEmpty()) return Map.of();

        Map<Long, Integer> result = new HashMap<>();
        for(Long lessonId : lessonIds) {
            int count = assignmentRepo.findByLesson_Id(lessonId).size();
            result.put(lessonId, count);
        }
        return result;
    }

    @Override
    public Map<Long, Integer> countAssignmentsByCourseIds(List<Long> courseIds) {
        if(courseIds == null || courseIds.isEmpty()) return Map.of();

        Map<Long, Integer> result = new HashMap<>();
        for(Long courseId : courseIds) {
            int count = assignmentRepo.findByCourse_Id(courseId).size();
            result.put(courseId,count);
        }
        return result;
    }

    @Override
    public Double averagePointsForAssignment(long assignmentId) {
        var submissions = submissionRepository.findByAssignment_Id(assignmentId);
        if(submissions.isEmpty()) return null;

        return submissions.stream()
                .filter(s -> s.getPointsAwarded() != null)
                .mapToDouble(s -> s.getPointsAwarded().doubleValue())
                .average()
                .orElse(Double.NaN);
    }

    @Override
    public OpenTaskCounts countOpenUpcomingAndOverdue(long studentId, List<Long> courseIds, OffsetDateTime now) {
        if (courseIds == null || courseIds.isEmpty()) return new OpenTaskCounts( 0L, 0L);

        Long upcoming = 0L;
        Long overdue = 0L;

        for(Long courseId:courseIds) {
            var assignments = assignmentRepo.findByCourse_Id(courseId);


            for (var a : assignments) {
                // nur noch nicht abgegebene Aufgaben berücksichtigen
                boolean hasSubmission = submissionRepository.existsByAssignment_IdAndStudent_Id(a.getId(), studentId);
                if (hasSubmission) continue;

                if (a.getDueDate() != null && a.getDueDate().isAfter(now)) upcoming++;
                if (a.getDueDate() != null && a.getDueDate().isBefore(now)) overdue++;
            }

        }

        return new OpenTaskCounts(upcoming, overdue);

    }

    @Override
    public Optional<Assignment> findNextAssignmentByLessonIds(
            Collection<Long> lessonIds,
            OffsetDateTime now
    ) {
        if (lessonIds == null || lessonIds.isEmpty()) return Optional.empty();

        var all = assignmentRepo.findByLesson_IdIn(lessonIds);

        return all.stream()
                .filter(a -> a.getDueDate() != null && !a.getDueDate().isBefore(now))
                .min(Comparator
                        .comparing(Assignment::getDueDate)
                        .thenComparing(Assignment::getId));
    }

}
