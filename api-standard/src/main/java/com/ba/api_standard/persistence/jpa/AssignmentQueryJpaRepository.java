package com.ba.api_standard.persistence.jpa;

import com.ba.core.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface AssignmentQueryJpaRepository extends JpaRepository<Assignment, Long> {

    @Query("""
    select l.course.id, count(a)
    from Assignment a
    join a.lesson l
    where l.course.id in :courseIds
    group by l.course.id
""")
    List<Object[]> countAssignmentsByCourseIdsRaw(@Param("courseIds") List<Long> courseIds);


    @Query("""
              select a.lesson.id, count(a)
              from Assignment a
              where a.lesson.id in (:lessonIds)
              group by a.lesson.id
            """)
    List<Object[]> countAssignmentsByLessonIdsRaw(@Param("lessonIds") List<Long> lessonIds);


    @Query("""
  select avg(s.pointsAwarded)
  from Submission s
  where s.assignment.id = :assignmentId
    and s.pointsAwarded is not null
""")
    Double averagePointsForAssignment(@Param("assignmentId") long assignmentId);


    @Query("""
  select
    sum(case when a.dueDate > :now then 1 else 0 end),
    sum(case when a.dueDate <= :now then 1 else 0 end)
  from Assignment a
  join a.lesson l
  join l.course c
  where c.id in (:courseIds)
    and not exists (
        select 1
        from Submission s
        where s.assignment.id = a.id
          and s.student.id = :studentId
    )
""")
    List<Object[]> countOpenUpcomingAndOverdueRaw(
            @Param("studentId") long studentId,
            @Param("courseIds") List<Long> courseIds,
            @Param("now") OffsetDateTime now
    );

    @Query("""
    select a
    from Assignment a
    where a.lesson.id in :lessonIds
      and a.dueDate is not null
      and a.dueDate >= :now
    order by a.dueDate asc, a.id asc
""")
    List<Assignment> findNextAssignmentByLessonIdsRaw(
            @Param("lessonIds") List<Long> lessonIds,
            @Param("now") OffsetDateTime now
    );

}
