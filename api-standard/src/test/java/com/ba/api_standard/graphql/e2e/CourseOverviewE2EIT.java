package com.ba.api_standard.graphql.e2e;

import com.ba.api_standard.ApiStandardApplication;
import com.ba.api_standard.config.ApiStandardJpaTestConfig;
import com.ba.api_standard.config.AppTestOverrides;
import com.ba.api_standard.persistence.jpa.*;
import com.ba.core.model.*;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.EnrollmentRepository;
import com.ba.core.repository.jpa.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.time.Clock;
import java.time.OffsetDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@Testcontainers
@SpringBootTest(
        classes = ApiStandardApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("graphql")
class CourseOverviewE2EIT {

    @LocalServerPort
    int port;

    private HttpGraphQlTester graphQlTester;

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
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @BeforeEach
    void setUp() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port + "/graphql")
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();

        this.graphQlTester = HttpGraphQlTester.create(client);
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



    @Test
    void graphql_up() {
        graphQlTester.document("query { __typename }")
                .execute()
                .path("__typename").hasValue();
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
        enrollmentRepo.save(enrollment);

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
        assignment = assignmentJpaRepository.save(assignment);


        userJpaRepository.flush();
        courseJpaRepository.flush();
        enrollmentRepo.flush();
        lessonQueryJpaRepository.flush();
        assignmentJpaRepository.flush();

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
                nextAssignment {
                  id
                  title
                  dueDate
                  daysLeft
                }
              }
            }
            """;

        // Act
        GraphQlTester.Response response = graphQlTester.document(query)
                .variable("userId", String.valueOf(userId))
                .variable("courseId", courseId)
                .execute();

        // Assert
        response.path("courseOverview.course.id")
                .entity(Long.class)
                .isEqualTo(courseId);

        response.path("courseOverview.lessons[*].id")
                .entityList(Long.class)
                .contains(lesson.getId());

        response.path("courseOverview.assignmentCountsByLessonId[*].count")
                .entityList(Integer.class)
                .contains(1);

        // ---- NEW: nextAssignment asserts ----
        response.path("courseOverview.nextAssignment.id")
                .entity(Long.class)
                .isEqualTo(assignment.getId());

        response.path("courseOverview.nextAssignment.title")
                .entity(String.class)
                .isEqualTo("Assignment 1");

        response.path("courseOverview.nextAssignment.dueDate")
                .entity(String.class)
                .satisfies(s -> assertThat(s).isNotBlank());

        response.path("courseOverview.nextAssignment.daysLeft")
                .entity(Integer.class)
                .satisfies(d -> assertThat(d).isGreaterThanOrEqualTo(0));
    }
}
