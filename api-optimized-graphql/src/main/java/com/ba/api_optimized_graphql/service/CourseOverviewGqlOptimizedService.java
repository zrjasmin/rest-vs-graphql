package com.ba.api_optimized_graphql.service;

import com.ba.api_optimized_graphql.model.CourseOverviewRef;
import com.ba.api_optimized_graphql.model.LessonCountModel;
import com.ba.api_optimized_graphql.model.NextAssignmentModel;
import com.ba.api_optimized_graphql.model.ProgressModel;
import com.ba.core.model.*;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Profile("optimized")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseOverviewGqlOptimizedService {

    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final EnrollmentQueryRepository enrollmentQuery;
    private final AssignmentQueryRepository assignmentQuery;
    private final SubmissionQueryRepository submissionQuery;

    public Course getCourse(long courseId) {
        return courseRepo.findByIdWithInstructor(courseId)
                .orElseThrow(() -> new NoSuchElementException("Course not found: " + courseId));
    }

    public EnrollmentStatus getEnrollmentStatus(long studentId, long courseId) {
        return enrollmentQuery.findStatusByUserAndCourse(studentId, courseId)
                .orElseThrow(() -> new NoSuchElementException("Enrollment not found"));
    }

    public Map<CourseOverviewRef, List<Lesson>> getLessonsByRefs(List<CourseOverviewRef> refs) {
        List<Long> courseIds = distinctCourseIds(refs);

        Map<Long, List<Lesson>> lessonsByCourseId = getLessonsByCourseIds(courseIds);

        Map<CourseOverviewRef, List<Lesson>> out = new LinkedHashMap<>();
        for (CourseOverviewRef ref : refs) {
            out.put(ref, lessonsByCourseId.getOrDefault(ref.courseId(), List.of()));
        }
        return out;
    }

    public Map<CourseOverviewRef, List<LessonCountModel>> getAssignmentCountsByLessonByRefs(List<CourseOverviewRef> refs) {
        List<Long> courseIds = distinctCourseIds(refs);

        Map<Long, List<Lesson>> lessonsByCourseId = getLessonsByCourseIds(courseIds);

        List<Long> lessonIds = lessonsByCourseId.values().stream()
                .flatMap(List::stream)
                .map(Lesson::getId)
                .distinct()
                .toList();

        Map<Long, Integer> countsByLessonId =
                lessonIds.isEmpty() ? Map.of() : assignmentQuery.countAssignmentsByLessonIds(lessonIds);

        // erst courseId -> list<LessonCountModel>
        Map<Long, List<LessonCountModel>> byCourseId = new HashMap<>();
        for (Long courseId : courseIds) {
            List<LessonCountModel> list = lessonsByCourseId.getOrDefault(courseId, List.of()).stream()
                    .map(l -> new LessonCountModel(l.getId(), countsByLessonId.getOrDefault(l.getId(), 0)))
                    .toList();
            byCourseId.put(courseId, list);
        }

        // dann ref -> list
        Map<CourseOverviewRef, List<LessonCountModel>> out = new LinkedHashMap<>();
        for (CourseOverviewRef ref : refs) {
            out.put(ref, byCourseId.getOrDefault(ref.courseId(), List.of()));
        }
        return out;
    }

    public Map<CourseOverviewRef, ProgressModel> getProgressByRefs(List<CourseOverviewRef> refs) {
        List<Long> courseIds = refs.stream().map(CourseOverviewRef::courseId).distinct().toList();

        // 1x Query statt pro ref
        Map<Long, Integer> totalByCourseId = assignmentQuery.countAssignmentsByCourseIds(courseIds);

        Map<CourseOverviewRef, ProgressModel> out = new LinkedHashMap<>();
        for (CourseOverviewRef ref : refs) {
            long submittedL = submissionQuery.countSubmittedByUserAndCourse(ref.studentId(), ref.courseId()); // noch “naiv”
            int total = totalByCourseId.getOrDefault(ref.courseId(), 0);

            int submitted = submittedL > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) submittedL;
            int pct = total == 0 ? 0 : (int) Math.round((submitted * 100.0) / total);

            out.put(ref, new ProgressModel(submitted, total, pct));
        }
        return out;
    }

    public Map<CourseOverviewRef, NextAssignmentModel> getNextAssignmentByRefs(List<CourseOverviewRef> refs) {

        List<Long> courseIds = distinctCourseIds(refs);
        Map<Long, List<Lesson>> lessonsByCourseId = getLessonsByCourseIds(courseIds);

        OffsetDateTime now = OffsetDateTime.now();

        Map<Long, NextAssignmentModel> byCourseId = new HashMap<>();

        for (Long courseId : courseIds) {

            List<Long> lessonIds = lessonsByCourseId.getOrDefault(courseId, List.of())
                    .stream()
                    .map(Lesson::getId)
                    .toList();

            NextAssignmentModel model = null;

            if (!lessonIds.isEmpty()) {
                model = assignmentQuery
                        .findNextAssignmentByLessonIds(lessonIds, now)
                        .map(a -> {

                            var due = a.getDueDate();
                            String dueStr = due == null ? null : due.toString();

                            Integer daysLeft = null;
                            if (due != null) {
                                long d = ChronoUnit.DAYS.between(
                                        now.toLocalDate(),
                                        due.toLocalDate()
                                );
                                daysLeft = (int) Math.max(0, d);
                            }

                            return new NextAssignmentModel(
                                    a.getId(),
                                    a.getTitle(),
                                    dueStr,
                                    daysLeft
                            );
                        })
                        .orElse(null);
            }

            byCourseId.put(courseId, model);
        }

        Map<CourseOverviewRef, NextAssignmentModel> out = new LinkedHashMap<>();
        for (CourseOverviewRef ref : refs) {
            out.put(ref, byCourseId.get(ref.courseId()));
        }

        return out;
    }

    // -------- helpers --------

    private List<Long> distinctCourseIds(List<CourseOverviewRef> refs) {
        return refs.stream()
                .map(CourseOverviewRef::courseId)
                .distinct()
                .toList();
    }

    private Map<Long, List<Lesson>> getLessonsByCourseIds(List<Long> courseIds) {
        if (courseIds.isEmpty()) return Map.of();

        List<Lesson> lessons = lessonRepo.findByCourse_IdIn(courseIds);

        Map<Long, List<Lesson>> grouped = lessons.stream()
                .collect(Collectors.groupingBy(l -> l.getCourse().getId()));

        courseIds.forEach(id -> grouped.putIfAbsent(id, List.of()));
        return grouped;
    }


}