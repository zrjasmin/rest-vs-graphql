package com.ba.core.repository.jpa;

import com.ba.core.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;


public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    @Query("""
        select a
        from Assignment a
        where a.lesson.course.id = :courseId
        order by a.dueDate asc
    """)
    List<Assignment> findByCourse_Id(@Param("courseId") long courseId);

    @Query("""
        select a
        from Assignment a
        where a.lesson.id = :lessonId
        order by a.dueDate asc
    """)
    List<Assignment> findByLesson_Id(@Param("lessonId") long lessonId);

    @Query("""
        select a.lesson.course.id
        from Assignment a
        where a.id = :assignmentId
    """)
    Optional<Long> findCourseIdByAssignmentId(@Param("assignmentId") long assignmentId);


    List<Assignment> findByLesson_IdIn(Collection<Long> lessonIds);
}
