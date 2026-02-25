package com.ba.api_optimized_graphql.persistence.naive;

import com.ba.core.model.Assignment;
import com.ba.core.model.Submission;
import com.ba.core.repository.jpa.AssignmentRepository;
import com.ba.core.repository.jpa.SubmissionRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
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

    private final SubmissionRepository submissionRepo;
    private final AssignmentRepository assignmentRepo;

    @Override
    public Double avgPointsByAssignmentId(long assignmentId) {
        List<Submission> submissions = submissionRepo.findByAssignment_Id(assignmentId);

        long sum = 0;
        long n = 0;

        for (Submission s : submissions) {
            if (s.getPointsAwarded() != null) {
                sum += s.getPointsAwarded();
                n++;
            }
        }
        if (n == 0) return null;
        return sum / (double) n;
    }

    @Override
    public long countSubmittedByUserAndCourse(long studentId, long courseId) {
        List<Assignment> assignments = assignmentRepo.findByCourse_Id(courseId);

        long count = 0;
        for (Assignment a : assignments) {
            boolean submitted = submissionRepo.existsByAssignment_IdAndStudent_Id(a.getId(), studentId);
            if (submitted) count++;
        }
        return count;
    }

    @Override
    public Map<Long, Integer> countSubmissionsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        Map<Long, Integer> result = new HashMap<>();
        for (Long courseId : courseIds) {
            int count = 0;

            var assignments = assignmentRepo.findByCourse_Id(courseId);
            for (var a : assignments) {
                count += submissionRepo.findByAssignment_Id(a.getId()).size();
            }

            result.put(courseId, count);
        }
        return result;
    }
}