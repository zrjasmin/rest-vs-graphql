package com.ba.api_standard.config;

import com.ba.api_standard.persistence.adapter.*;
import com.ba.api_standard.persistence.jpa.*;
import com.ba.api_standard.testcase.*;
import com.ba.core.repository.jpa.*;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.LessonQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
import com.ba.core.service.UserService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class JpaTestConfig {

    @Bean
    AssignmentQueryRepositoryJpaAdapter assignmentRepositoryJpaAdapter(
            AssignmentQueryJpaRepository assignmentJpaRepository
    ) {
        return new AssignmentQueryRepositoryJpaAdapter(assignmentJpaRepository);
    }

    @Bean
    AssignmentQueryRepository assignmentQueryRepository(AssignmentQueryRepositoryJpaAdapter adapter) {
        return adapter;
    }




    @Bean
    EnrollmentQueryRepositoryJpaAdapter enrollmentRepositoryJpaAdapter(
            EnrollmentQueryJpaRepository enrollmentRepositoryJpaAdapter
    ) {
        return new EnrollmentQueryRepositoryJpaAdapter(enrollmentRepositoryJpaAdapter);
    }

    @Bean
    EnrollmentQueryRepository enrollmentQueryRepository(EnrollmentQueryRepositoryJpaAdapter adapter) {
        return adapter;
    }

    @Bean
    SubmissionQueryRepositoryJpaAdapter submissionRepositoryJpaAdapter(
            SubmissionQueryJpaRepository submissionJpaRepository
    ) {
        return new SubmissionQueryRepositoryJpaAdapter(submissionJpaRepository);
    }

    @Bean
    SubmissionQueryRepository submissionQueryRepository(SubmissionQueryRepositoryJpaAdapter adapter) {
        return adapter;
    }
    @Bean
    LessonQueryRepositoryJpaAdapter lessonRepositoryJpaAdapter(
            LessonQueryJpaRepository lessonQueryJpaRepository
    ) {
        return new LessonQueryRepositoryJpaAdapter(lessonQueryJpaRepository);
    }

    @Bean
    LessonQueryRepository lessonQueryRepository(LessonQueryRepositoryJpaAdapter adapter) {
        return adapter;
    }

    @Bean
    UserService userService(UserRepository userRepository) {
        return new UserService(userRepository);
    }


    @Bean
    CourseOverviewTestCase courseOverviewTestCase(
            CourseRepository courseRepository,
            LessonRepository lessonRepository,
            AssignmentRepository assignmentRepository,
            AssignmentQueryRepository assignmentQueryRepository,
            EnrollmentQueryRepository enrollmentQueryRepository,
            SubmissionQueryRepository submissionQueryRepository
    ) {
        return new CourseOverviewTestCase(
                courseRepository,
                lessonRepository,
                assignmentRepository,
                assignmentQueryRepository,
                enrollmentQueryRepository,
                submissionQueryRepository
        );
    }


    @Bean
    InstructorCourseSummaryTestCase instructorCourseSummaryTestCase(
            CourseRepository courseRepository,
            EnrollmentQueryRepository enrollmentQueryRepository,
            AssignmentQueryRepository assignmentQueryRepository,
            SubmissionQueryRepository submissionQueryRepository
    ) {
        return new InstructorCourseSummaryTestCase(
                courseRepository, enrollmentQueryRepository, assignmentQueryRepository, submissionQueryRepository
        );
    }

}
