package com.ba.core.repository.jpa;

import com.ba.core.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("""
        select c
        from Course c
        join fetch c.instructor
        where c.id = :courseId
    """)
    Optional<Course> findByIdWithInstructor(@Param("courseId") long courseId);

    List<Course> findByInstructor_Id(long instructorId);

    List<Course> findByInstructor_IdIn(Collection<Long> instructorIds);
}