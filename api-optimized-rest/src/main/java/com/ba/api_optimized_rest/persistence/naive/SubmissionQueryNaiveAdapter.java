package com.ba.api_optimized_rest.persistence.naive;

import com.ba.core.repository.jpa.AssignmentRepository;
import com.ba.core.repository.jpa.SubmissionRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@Profile("naive")
@RequiredArgsConstructor
public class SubmissionQueryNaiveAdapter implements SubmissionQueryRepository {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;

    @Override
    public Double avgPointsByAssignmentId(long assignmentId) {
        // Naiv: alle Submissions laden und in Java avg bilden
        var subs = submissionRepository.findByAssignment_Id(assignmentId);
        if (subs.isEmpty()) return null;

        double avg = subs.stream()
                .filter(s -> s.getPointsAwarded() != null)
                .mapToDouble(s -> s.getPointsAwarded().doubleValue())
                .average()
                .orElse(Double.NaN);

        return Double.isNaN(avg) ? null : avg;
    }

    @Override
    public long countSubmittedByUserAndCourse(long studentId, long courseId) {
        // Naiv: alle Assignments des Courses laden, dann pro Assignment exists(...) -> N+1
        var assignments = assignmentRepository.findByCourse_Id(courseId);

        long submitted = 0;
        for (var a : assignments) {
            if (submissionRepository.existsByAssignment_IdAndStudent_Id(a.getId(), studentId)) {
                submitted++;
            }
        }
        return submitted;
    }

    @Override
    public Map<Long, Integer> countSubmissionsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        // Naiv / N+1: pro courseId alle Assignments laden, dann pro Assignment alle Submissions laden
        Map<Long, Integer> result = new HashMap<>();

        for (Long courseId : courseIds) {
            int count = 0;

            var assignments = assignmentRepository.findByCourse_Id(courseId);
            for (var a : assignments) {
                count += submissionRepository.findByAssignment_Id(a.getId()).size();
            }

            result.put(courseId, count);
        }

        return result;
    }
}