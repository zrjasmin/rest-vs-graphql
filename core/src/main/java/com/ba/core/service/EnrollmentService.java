package com.ba.core.service;

import com.ba.core.exception.ConflictException;
import com.ba.core.model.Enrollment;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Role;
import com.ba.core.repository.jpa.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserService userService;
    private final CourseService courseService;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            UserService userService,
            CourseService courseService) {
        this.enrollmentRepository = enrollmentRepository;
        this.userService = userService;
        this.courseService = courseService;
    }

    public boolean isEnrolled(long studentId, long courseId) {
        return enrollmentRepository.existsByStudent_IdAndCourse_Id(studentId, courseId);
    }

    public List<Enrollment> findByStudentId(long studentId) {
        return enrollmentRepository.findByStudent_Id(studentId);
    }
    public List<Enrollment> findByCourseId(long courseId) {

        return enrollmentRepository.findByCourse_Id(courseId );
    }

    public Optional<Enrollment> findByStudentIdAndCourseId(long studentId, long courseId) {
        return enrollmentRepository.findByStudent_IdAndCourse_Id(studentId, courseId);
    }

    public Enrollment  enrollStudent(long studentId, long courseId) {
        //Eigenschaften prüfen
        userService.assertRole(studentId, Role.STUDENT);

        if(enrollmentRepository.existsByStudent_IdAndCourse_Id(studentId, courseId)) {
            throw new ConflictException("Student is already enrolled in course");
        }

        //Entität bauen
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(userService.getUserById(studentId));
        enrollment.setCourse(courseService.getCourseById(courseId));
        enrollment.setEnrolledAt(OffsetDateTime.now());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);

        return enrollmentRepository.save(enrollment);
    }





}
