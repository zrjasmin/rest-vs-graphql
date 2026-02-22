package com.ba.core.repository.jpa;

import com.ba.core.model.Enrollment;
import com.ba.core.model.EnrollmentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {


    List<Enrollment> findByStudent_Id(long studentId);

    List<Enrollment> findByCourse_Id(long courseId);

    Optional<Enrollment> findByStudent_IdAndCourse_Id(long studentId, long courseId);

    boolean existsByStudent_IdAndCourse_Id(long studentId, long courseId);


     @Query("""
       select e from Enrollment e
       join fetch e.course
       where e.student.id = :studentId
         and e.status = :status
     """)
     List<Enrollment> findActiveEnrollmentsWithCourse(@Param("studentId") long studentId,
                                                      @Param("status") EnrollmentStatus status);
}