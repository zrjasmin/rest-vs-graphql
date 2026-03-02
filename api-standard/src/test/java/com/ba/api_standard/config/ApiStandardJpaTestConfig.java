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
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

@TestConfiguration
public class ApiStandardJpaTestConfig {

    @Bean
    @ConditionalOnMissingBean(AssignmentQueryRepository.class)
    AssignmentQueryRepository assignmentQueryRepository(AssignmentQueryJpaRepository jpaRepo) {
        return new AssignmentQueryRepositoryJpaAdapter(jpaRepo);
    }

    @Bean
    @ConditionalOnMissingBean(EnrollmentQueryRepository.class)
    EnrollmentQueryRepository enrollmentQueryRepository(EnrollmentQueryJpaRepository jpaRepo) {
        return new EnrollmentQueryRepositoryJpaAdapter(jpaRepo);
    }

    @Bean
    @ConditionalOnMissingBean(SubmissionQueryRepository.class)
    SubmissionQueryRepository submissionQueryRepository(SubmissionQueryJpaRepository jpaRepo) {
        return new SubmissionQueryRepositoryJpaAdapter(jpaRepo);
    }

    @Bean
    @ConditionalOnMissingBean(LessonQueryRepository.class)
    LessonQueryRepository lessonQueryRepository(LessonQueryJpaRepository jpaRepo) {
        return new LessonQueryRepositoryJpaAdapter(jpaRepo);
    }



    @Bean
    UserService userService(UserRepository userRepository) {
        return new UserService(userRepository);
    }


   ;
    @Bean
    CourseOverviewTestCase courseOverviewTestCase(
            CourseRepository courseRepository,
            LessonRepository lessonRepository,
            AssignmentRepository assignmentRepository,
            AssignmentQueryRepository assignmentQueryRepository,
            EnrollmentQueryRepository enrollmentQueryRepository,
            SubmissionQueryRepository submissionQueryRepository,
            Clock clock
    ) {
        return new CourseOverviewTestCase(
                courseRepository,
                lessonRepository,
                assignmentRepository,
                assignmentQueryRepository,
                enrollmentQueryRepository,
                submissionQueryRepository,
                clock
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
