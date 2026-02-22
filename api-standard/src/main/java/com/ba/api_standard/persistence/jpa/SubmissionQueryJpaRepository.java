package com.ba.api_standard.persistence.jpa;

import com.ba.core.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubmissionQueryJpaRepository extends JpaRepository<Submission, Long> {

    @Query("""
                select avg(s.pointsAwarded)
                from Submission s
                where s.assignment.id = :assignmentId
                     and s.pointsAwarded is not null
            """)
    Double avgPointsByAssignmentId(@Param("assignmentId") long assignmentId);

    // 2) Count Submissions eines Students in einem Kurs
    @Query("""
              select count(s)
              from Submission s
              join s.assignment a
              join a.lesson l
              join l.course c
              where s.student.id = :userId
                and c.id = :courseId
            """)
    long countSubmittedByUserAndCourse(@Param("userId") long userId,
                                       @Param("courseId") long courseId);

    // 3) Count Submissions pro KursId (Raw => Adapter baut Map)
    @Query("""
              select c.id, count(s)
              from Submission s
              join s.assignment a
              join a.lesson l
              join l.course c
              where c.id in (:courseIds)
              group by c.id
            """)
    List<Object[]> countSubmissionsByCourseIdsRaw(@Param("courseIds") List<Long> courseIds);


}
