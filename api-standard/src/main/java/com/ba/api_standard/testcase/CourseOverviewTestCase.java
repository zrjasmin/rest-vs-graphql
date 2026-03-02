package com.ba.api_standard.testcase;

import com.ba.core.model.Course;
import com.ba.core.model.EnrollmentStatus;
import com.ba.core.model.Lesson;
import com.ba.api_standard.testcase.result.CourseOverviewResult;
import com.ba.core.repository.jpa.AssignmentRepository;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class CourseOverviewTestCase {

    private final CourseRepository courseRepository;
    private final AssignmentQueryRepository assignmentQueryRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final EnrollmentQueryRepository enrollmentQueryRepository;
    private final SubmissionQueryRepository submissionQueryRepository;

    private final Clock clock;

    public CourseOverviewTestCase(
            CourseRepository courseRepository,
            LessonRepository lessonRepository,
            AssignmentRepository assignmentRepository,
            AssignmentQueryRepository assignmentQueryRepository,
            EnrollmentQueryRepository enrollmentQueryRepository,
            SubmissionQueryRepository submissionQueryRepository,
            Clock clock
    ) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.assignmentQueryRepository = assignmentQueryRepository;
        this.enrollmentQueryRepository = enrollmentQueryRepository;
        this.submissionQueryRepository = submissionQueryRepository;
        this.clock = clock;
    }

    public CourseOverviewResult getCourseOverview(long courseId, long userId) {

        Course course = courseRepository.findByIdWithInstructor(courseId)
                .orElseThrow(()-> new EntityNotFoundException("Course not found: "+ courseId));


        //Sortierte Lesson-Liste
        Sort lessonSort = Sort.by(Sort.Direction.ASC, "position");
        List<Lesson> lessons = lessonRepository.findByCourse_IdOrderByPositionAsc(courseId);
        List<Long> lessonIds = lessons.stream().map(Lesson::getId).toList();

        Map<Long, Integer> assignmentCounts =
                lessonIds.isEmpty() ? Map.of() : assignmentQueryRepository.countAssignmentsByLessonIds(lessonIds);

        EnrollmentStatus status =
                enrollmentQueryRepository
                        .findStatusByUserAndCourse(userId, courseId)
                        .orElse(EnrollmentStatus.NONE);

        int totalAssignments = assignmentCounts.values().stream().mapToInt(Integer::intValue).sum();

        int submittedAssignments = 0;
        if (status != EnrollmentStatus.NONE && totalAssignments > 0) {
            submittedAssignments =
                    Math.toIntExact(submissionQueryRepository
                            .countSubmittedByUserAndCourse(userId, courseId)
                    );
        }
        int percentage = totalAssignments == 0
                ? 0
                : (int) Math.round((submittedAssignments * 100.0) / totalAssignments);

        var progress = new CourseOverviewResult.Progress(submittedAssignments, totalAssignments, percentage);

        var now = OffsetDateTime.now(clock);

        var nextEntity = lessonIds.isEmpty()
                ? null
                : assignmentQueryRepository.findNextAssignmentByLessonIds(lessonIds, now).orElse(null);

        // (Schema/REST/GraphQL kann String wollen -> dann dueDate.toString())
        CourseOverviewResult.NextAssignment nextAssignment =
                nextEntity == null ? null :
                        new CourseOverviewResult.NextAssignment(
                                nextEntity.getId(),
                                nextEntity.getTitle(),
                                nextEntity.getDueDate() == null ? null : nextEntity.getDueDate().toString(),
                                nextEntity.getDueDate() == null ? null : (int) Math.max(
                                        0,
                                        java.time.temporal.ChronoUnit.DAYS.between(
                                                now.toLocalDate(),
                                                nextEntity.getDueDate().toLocalDate()
                                        )
                                )
                        );

        System.out.println("NOW=" + now);
        System.out.println("NEXT=" + (nextEntity == null ? null : nextEntity.getTitle() + " due=" + nextEntity.getDueDate()));
        return new CourseOverviewResult(
                course,
                status,
                progress,
                lessons,
                assignmentCounts,
                nextAssignment
        );

    }











}
