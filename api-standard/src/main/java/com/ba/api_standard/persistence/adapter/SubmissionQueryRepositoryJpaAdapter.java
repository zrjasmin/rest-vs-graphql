package com.ba.api_standard.persistence.adapter;

import com.ba.api_standard.persistence.jpa.SubmissionQueryJpaRepository;
import com.ba.core.model.Submission;
import com.ba.core.repository.query.SubmissionQueryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SubmissionQueryRepositoryJpaAdapter implements SubmissionQueryRepository {

    private final SubmissionQueryJpaRepository jpa;

    public SubmissionQueryRepositoryJpaAdapter(SubmissionQueryJpaRepository jpa) {
        this.jpa = jpa;
    }

    public Submission save(Submission submission) {
        return jpa.save(submission);
    }

    @Override
    public Double avgPointsByAssignmentId(long assignmentId) {
        // kann null sein, wenn es keine Submissions gibt
        return jpa.avgPointsByAssignmentId(assignmentId);
    }

    @Override
    public long countSubmittedByUserAndCourse(long studentId, long courseId) {
        return jpa.countSubmittedByUserAndCourse(studentId, courseId);
    }

    @Override
    public Map<Long, Integer> countSubmissionsByCourseIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) return Map.of();

        return jpa.countSubmissionsByCourseIdsRaw(courseIds).stream()
                .collect(Collectors.toMap(
                        r -> (Long) r[0],
                        r -> ((Number) r[1]).intValue()
                ));
    }


}
