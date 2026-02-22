package com.ba.core.repository.jpa;

import com.ba.core.model.Submission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {


    List<Submission> findByAssignment_Id(long assignmentId);

    Optional<Submission> findByAssignment_IdAndStudent_Id(long assignmentId, long studentId);

    boolean existsByAssignment_IdAndStudent_Id(long assignmentId, long studentId);

    @Query("""
        select s
        from Submission s
        join fetch s.student
        where s.assignment.id = :assignmentId
    """)
    List<Submission> findByAssignmentIdWithStudent(@Param("assignmentId") long assignmentId);
}