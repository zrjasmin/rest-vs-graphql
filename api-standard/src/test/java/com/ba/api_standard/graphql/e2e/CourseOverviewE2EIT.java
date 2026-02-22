package com.ba.api_standard.graphql.e2e;

import com.ba.api_standard.config.AppTestOverrides;
import com.ba.api_standard.persistence.jpa.*;
import com.ba.core.model.*;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.EnrollmentRepository;
import com.ba.core.repository.jpa.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.time.Clock;
import java.time.OffsetDateTime;

@Testcontainers
@SpringBootTest()
@AutoConfigureGraphQlTester
@Import(AppTestOverrides.class)
class CourseOverviewE2EIT {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("testdb")
                    .withUsername("bd")
                    .withPassword("test");

    @DynamicPropertySource
    static void registerPgProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @Autowired
    AssignmentQueryJpaRepository assignmentJpaRepository;
    @Autowired
    EnrollmentRepository enrollmentRepo;

    @Autowired
    CourseRepository courseJpaRepository;

    @Autowired
    UserRepository userJpaRepository;

    @Autowired
    LessonQueryJpaRepository lessonQueryJpaRepository;

    @Autowired
    Clock clock;

    @Autowired
    GraphQlTester graphQlTester;


    @Test
    void contextLoads_andQueryWorks() {

        graphQlTester.document("""
                        query {
                          __typename
                        }
                        """)
                .execute()
                .errors()
                .verify();
    }

    @Test
    void courseOverview_endToEnd_returnsData() {
        // -------- Arrange: Seed minimal Data --------
        User instructor = new User();
        instructor.setName("instructor1");
        instructor.setEmail("instructor@mail.com");
        instructor.setRole(Role.INSTRUCTOR);
        instructor = userJpaRepository.save(instructor);

        User student = new User();
        student.setName("student");
        student.setEmail("student@mail.com");
        student.setRole(Role.STUDENT);
        student = userJpaRepository.save(student);

        Course course = new Course();
        course.setInstructor(instructor);
        course.setTitle("Test Course");
        course = courseJpaRepository.save(course);

        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setStudent(student);
        enrollment.setEnrolledAt(OffsetDateTime.now(clock));
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment = enrollmentRepo.save(enrollment);

        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lesson.setTitle("Lesson 1");
        lesson.setPosition(1);
        lesson = lessonQueryJpaRepository.save(lesson);

        Assignment assignment = new Assignment();
        assignment.setTitle("Assignment 1");
        assignment.setMaxPoints(50);
        assignment.setLesson(lesson);
        assignment.setDueDate(OffsetDateTime.now(clock).plusDays(1));
        assignmentJpaRepository.save(assignment);

        long userId = student.getId();
        long courseId = course.getId();

        String query = """
                query($userId: ID!, $courseId: ID!) {
                  courseOverview(userId: $userId, courseId: $courseId) {
                    course { id }
                    lessons { id }
                    assignmentCountsByLessonId {
                      lessonId
                      count
                    }
                  }
                }
                """;
// --------------------
        // Act
        // --------------------

        var response = graphQlTester.document(query)
                .variable("userId", userId)
                .variable("courseId", courseId)
                .execute()
                .errors()
                .verify();

        // --------------------
        // Assert
        // --------------------

        response.path("courseOverview.course.id")
                .entity(Long.class)
                .isEqualTo(courseId);

        response.path("courseOverview.lessons[*].id")
                .entityList(Long.class)
                .contains(lesson.getId());

        response.path("courseOverview.assignmentCountsByLessonId[*].count")
                .entityList(Integer.class)
                .contains(1);
    }
}
