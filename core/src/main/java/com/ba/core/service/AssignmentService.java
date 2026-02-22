package com.ba.core.service;

import com.ba.core.exception.NotFoundException;
import com.ba.core.model.Assignment;
import com.ba.core.repository.jpa.AssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;

    public AssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }
    public Assignment getAssignmentById(long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new NotFoundException("Assignment nicht gefunden: " + assignmentId)
                );
    }



    public List<Assignment> getAssignmentsByCourseID(long courseId) {

        return assignmentRepository.findByCourse_Id(courseId);
    }

    public List<Assignment> getAssignmentsByLessonId(long lessonId) {
        return assignmentRepository.findByLesson_Id(lessonId);
    }
//
//
//    public Page<Assignment> getUpcomingAssignmentsByStudent(long studentId, Pageable pageable) {
//        if (pageable == null) {
//            throw new BadRequestException("pageable darf nicht null sein");
//        }
//
//        OffsetDateTime now = OffsetDateTime.now(clock);
//        return assignmentRepository.findUpcomingByStudentId(studentId, now, pageable);
//    }
//
    public Optional<Long> getCourseIdByAssignment(long assignmentId) {
        return assignmentRepository.findCourseIdByAssignmentId(assignmentId);

    }
}
