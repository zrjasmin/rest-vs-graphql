package com.ba.api_optimized_graphql.service;

import com.ba.api_optimized_graphql.model.*;
import com.ba.core.model.Course;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.EnrollmentRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Profile("optimized")
@RequiredArgsConstructor
public class CourseSummaryGqlOptimizedService {


    private final CourseRepository courseRepo;
    private final EnrollmentQueryRepository enrollmentQuery;
    private final AssignmentQueryRepository assignmentQuery;
    private final SubmissionQueryRepository submissionQuery;


    public Map<InstructorCourseSummaryRef, List<Course>> getCoursesByRefs(List<InstructorCourseSummaryRef> refs) {
        Map<Long, List<Course>> byInstructor = loadCoursesByInstructorIds(refs);

        Map<InstructorCourseSummaryRef, List<Course>> out = new LinkedHashMap<>();
        for (InstructorCourseSummaryRef ref : refs) {
            out.put(ref, byInstructor.getOrDefault(ref.instructorId(), List.of()));
        }
        return out;
    }

    public Map<InstructorCourseSummaryRef, List<CourseCountModel>> getEnrollmentCountsByCourseByRefs(List<InstructorCourseSummaryRef> refs) {
        Map<Long, List<Course>> byInstructor = loadCoursesByInstructorIds(refs);
        List<Long> allCourseIds = distinctCourseIds(byInstructor);

        Map<Long, Integer> counts = enrollmentQuery.countEnrollmentsByCourseIds(allCourseIds);

        return mapRefToCourseCounts(refs, byInstructor, counts);
    }

    public Map<InstructorCourseSummaryRef, List<CourseStatusCountModel>> getStatusCountsByCourseByRefs(List<InstructorCourseSummaryRef> refs) {
        Map<Long, List<Course>> byInstructor = loadCoursesByInstructorIds(refs);
        List<Long> allCourseIds = distinctCourseIds(byInstructor);

        Map<Long, EnrollmentQueryRepository.StatusCount> statusCounts =
                enrollmentQuery.countActiveCompletedByCourseIds(allCourseIds);

        Map<InstructorCourseSummaryRef, List<CourseStatusCountModel>> out = new LinkedHashMap<>();

        for (InstructorCourseSummaryRef ref : refs) {
            List<CourseStatusCountModel> list = byInstructor.getOrDefault(ref.instructorId(), List.of()).stream()
                    .map(c -> {
                        var sc = statusCounts.get(c.getId());
                        int active = sc == null ? 0 : sc.active();
                        int completed = sc == null ? 0 : sc.completed();
                        return new CourseStatusCountModel(
                                c.getId(),
                                new StatusCountModel(active, completed)
                        );
                    })
                    .toList();

            out.put(ref, list);
        }
        return out;
    }

    public Map<InstructorCourseSummaryRef, List<CourseCountModel>> getAssignmentCountsByCourseByRefs(List<InstructorCourseSummaryRef> refs) {
        Map<Long, List<Course>> byInstructor = loadCoursesByInstructorIds(refs);
        List<Long> allCourseIds = distinctCourseIds(byInstructor);

        Map<Long, Integer> counts = assignmentQuery.countAssignmentsByCourseIds(allCourseIds);

        return mapRefToCourseCounts(refs, byInstructor, counts);
    }

    public Map<InstructorCourseSummaryRef, List<CourseCountModel>> getSubmissionCountsByCourseByRefs(List<InstructorCourseSummaryRef> refs) {
        Map<Long, List<Course>> byInstructor = loadCoursesByInstructorIds(refs);
        List<Long> allCourseIds = distinctCourseIds(byInstructor);

        Map<Long, Integer> counts = submissionQuery.countSubmissionsByCourseIds(allCourseIds);

        return mapRefToCourseCounts(refs, byInstructor, counts);
    }

    // ----------------- helpers -----------------

    private Map<Long, List<Course>> loadCoursesByInstructorIds(List<InstructorCourseSummaryRef> refs) {
        List<Long> instructorIds = refs.stream()
                .map(InstructorCourseSummaryRef::instructorId)
                .distinct()
                .toList();
        List<Course> courses = courseRepo.findByInstructor_IdIn(instructorIds);

        Map<Long, List<Course>> map = courses.stream()
                .collect(Collectors.groupingBy(c -> c.getInstructor().getId()));

        // key completeness
        instructorIds.forEach(id -> map.putIfAbsent(id, List.of()));
        return map;
    }

    private List<Long> distinctCourseIds(Map<Long, List<Course>> byInstructor) {
        return byInstructor.values().stream()
                .flatMap(List::stream)
                .map(Course::getId)
                .distinct()
                .toList();
    }

    private Map<InstructorCourseSummaryRef, List<CourseCountModel>> mapRefToCourseCounts(
            List<InstructorCourseSummaryRef> refs,
            Map<Long, List<Course>> byInstructor,
            Map<Long, Integer> countsByCourseId
    ) {
        Map<InstructorCourseSummaryRef, List<CourseCountModel>> out = new LinkedHashMap<>();

        for (InstructorCourseSummaryRef ref : refs) {
            List<CourseCountModel> list = byInstructor.getOrDefault(ref.instructorId(), List.of()).stream()
                    .map(c -> new CourseCountModel(
                            c.getId(),
                            countsByCourseId.getOrDefault(c.getId(), 0)
                    ))
                    .toList();
            out.put(ref, list);
        }

        return out;
    }
}