package com.ba.api_standard.persistence.jpa;

import com.ba.core.model.Enrollment;
import com.ba.core.model.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentQueryJpaRepository extends JpaRepository<Enrollment, Long> {


    @Query("""
        select e.status
        from Enrollment e
        where e.student.id = :studentId
          and e.course.id = :courseId
    """)
    Optional<EnrollmentStatus> findStatusByUserAndCourse(
            @Param("studentId") long studentId,
            @Param("courseId") long courseId
    );


    @Query("""
        select e.course.id, count(e.id)
        from Enrollment e
        where e.course.id in :courseIds
        group by e.course.id
    """)
    List<Object[]> countEnrollmentsByCourseIdsRaw(
            @Param("courseIds") List<Long> courseIds
    );


    @Query("""
        select e.course.id,
               sum(case when e.status = com.ba.core.model.EnrollmentStatus.ACTIVE then 1 else 0 end),
               sum(case when e.status = com.ba.core.model.EnrollmentStatus.COMPLETED then 1 else 0 end)
        from Enrollment e
        where e.course.id in :courseIds
        group by e.course.id
    """)
    List<Object[]> countActiveCompletedByCourseIdsRaw(
            @Param("courseIds") List<Long> courseIds
    );

}
