package com.ba.core.service;

import com.ba.core.exception.BadRequestException;
import com.ba.core.exception.ForbiddenException;
import com.ba.core.exception.NotFoundException;
import com.ba.core.model.Assignment;
import com.ba.core.model.Role;
import com.ba.core.model.Submission;
import com.ba.core.repository.jpa.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final UserService userService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;
    private final Clock clock;


    public SubmissionService(
            SubmissionRepository submissionRepository,
            UserService userService,
            AssignmentService assignmentService,
            EnrollmentService enrollmentService,
            Clock clock

    ) {
        this.submissionRepository = submissionRepository;
        this.userService = userService;
        this.assignmentService = assignmentService;
        this.enrollmentService = enrollmentService;
        this.clock = clock;
    }

    public List<Submission> getSubmissionByAssignmentId(long assignmentId) {

        return submissionRepository.findByAssignment_Id(assignmentId);
    }

    public Optional<Submission> getSubmissionByAssignmentAndStudent(long assignmentId, long studentId) {
        return submissionRepository.findByAssignment_IdAndStudent_Id(assignmentId, studentId);
    }
//
//    public Double getAveragePoints(long assignmentId) {
//
//        return submissionRepository.a(assignmentId);
//
//    }

    //Student gibt Aufgabe ab
    @Transactional
    public void submitAssignment(long studentId, long assignmentId) {

        //Eigenschaften prüfen
        userService.assertRole(studentId, Role.STUDENT);
        Optional<Long> optionalCourseId = assignmentService.getCourseIdByAssignment(assignmentId);

        long courseId = optionalCourseId
                .orElseThrow(() -> new IllegalArgumentException("CourseId nicht gefunden"));


        // Assignment laden (existiert)
        Assignment assignment = assignmentService.getAssignmentById(assignmentId);

        //Ist Student eingeschrieben
        boolean enrolled = enrollmentService.isEnrolled(studentId, courseId);
        if(!enrolled) {
            throw new ForbiddenException("Student ist nicht in Kurs " + courseId + " eingschrieben");
        }

        //Create oder Update
        Submission submission = submissionRepository
                .findByAssignment_IdAndStudent_Id(assignmentId, studentId)
                .orElseGet(Submission::new);


        //falls neue Submission
        if(submission.getId() == null) {
            submission.setStudent(userService.getUserById(studentId));
            submission.setAssignment(assignment);
        }

        submission.setSubmittedAt(OffsetDateTime.now(clock));

        submissionRepository.save(submission);

    }

    //Instructor gibt Noten für Aufgabe ein
    @Transactional
    public Submission  gradeSubmission(long instructorId, long studentId, long assignmentId, int pointsAwarded) {
        userService.assertRole(instructorId, Role.INSTRUCTOR);

        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        if (pointsAwarded < 0 || pointsAwarded > assignment.getMaxPoints()) {
            throw new BadRequestException("pointsAwarded must be between 0 and " + assignment.getMaxPoints());
        }

        Submission submission = submissionRepository.findByAssignment_IdAndStudent_Id(assignmentId, studentId)
                .orElseThrow(() -> new NotFoundException("Submission not found"));

        submission.setPointsAwarded(pointsAwarded);
        submission.setGradedAt(OffsetDateTime.now(clock));

        return submissionRepository.save(submission);


    }

}
