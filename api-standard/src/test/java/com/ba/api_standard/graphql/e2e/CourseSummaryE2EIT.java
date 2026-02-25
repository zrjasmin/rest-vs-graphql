package com.ba.api_standard.graphql.e2e;

import com.ba.api_standard.ApiStandardApplication;
import com.ba.api_standard.config.ApiStandardJpaTestConfig;
import com.ba.api_standard.config.AppTestOverrides;
import com.ba.core.model.*;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.EnrollmentRepository;
import com.ba.core.repository.jpa.UserRepository;
import com.ba.api_standard.persistence.jpa.AssignmentQueryJpaRepository;
import com.ba.api_standard.persistence.jpa.LessonQueryJpaRepository;
import com.ba.api_standard.persistence.jpa.SubmissionQueryJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.context.ConfigurableApplicationContext;

import java.time.Clock;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(
        classes = ApiStandardApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("graphql")
class CourseSummaryE2EIT {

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



    @Test
    void graphql_up() {
        graphQlTester.document("query { __typename }")
                .execute()
                .path("__typename").hasValue();
    }

    // ---- deps for seeding ----
    @Autowired Clock clock;

    @Autowired UserRepository userRepo;
    @Autowired CourseRepository courseRepo;
    @Autowired EnrollmentRepository enrollmentRepo;
    @Autowired LessonQueryJpaRepository lessonRepo;
    @Autowired AssignmentQueryJpaRepository assignmentRepo;
    @Autowired SubmissionQueryJpaRepository submissionRepo;

    @Test
    void instructorCourseSummary_endToEnd_returnsAggregatedCounts() {
        // -------- Arrange: Seed --------
        User instructor = new User();
        instructor.setName("instructor");
        instructor.setEmail("instructor@mail.com");
        instructor.setRole(Role.INSTRUCTOR);
        instructor = userRepo.save(instructor);

        User s1 = new User();
        s1.setName("s1");
        s1.setEmail("s1@mail.com");
        s1.setRole(Role.STUDENT);
        s1 = userRepo.save(s1);

        User s2 = new User();
        s2.setName("s2");
        s2.setEmail("s2@mail.com");
        s2.setRole(Role.STUDENT);
        s2 = userRepo.save(s2);

        Course c1 = new Course();
        c1.setInstructor(instructor);
        c1.setTitle("C1");
        c1 = courseRepo.save(c1);

        Course c2 = new Course();
        c2.setInstructor(instructor);
        c2.setTitle("C2");
        c2 = courseRepo.save(c2);

        enrollmentRepo.save(enrollment(s1, c1, EnrollmentStatus.ACTIVE));
        enrollmentRepo.save(enrollment(s2, c1, EnrollmentStatus.COMPLETED));
        enrollmentRepo.save(enrollment(s1, c2, EnrollmentStatus.ACTIVE));

        Lesson c1l1 = lessonRepo.save(lesson(c1, "C1-L1", 1));
        Lesson c1l2 = lessonRepo.save(lesson(c1, "C1-L2", 2));
        Lesson c2l1 = lessonRepo.save(lesson(c2, "C2-L1", 1));

        Assignment a1 = assignmentRepo.save(assignment("a1", "a1 desc", OffsetDateTime.now(clock).plusDays(1), 100, c1l1));
        Assignment a2 = assignmentRepo.save(assignment("a2", "a2 desc", OffsetDateTime.now(clock).plusDays(2), 100, c1l1));
        Assignment a3 = assignmentRepo.save(assignment("a3", "a3 desc", OffsetDateTime.now(clock).plusDays(3), 100, c1l2));
        Assignment a4 = assignmentRepo.save(assignment("a4", "a4 desc", OffsetDateTime.now(clock).plusDays(1), 100, c2l1));

        submissionRepo.save(submission(s1, a1));
        submissionRepo.save(submission(s2, a1));
        submissionRepo.save(submission(s1, a2));
        submissionRepo.save(submission(s1, a3));
        submissionRepo.save(submission(s1, a4));

        userRepo.flush();
        courseRepo.flush();
        enrollmentRepo.flush();
        lessonRepo.flush();
        assignmentRepo.flush();
        submissionRepo.flush();

        long instructorId = instructor.getId();
        Long c1Id = c1.getId();
        Long c2Id = c2.getId();

        String query = """
            query($instructorId: ID!) {
              instructorCourseSummary(instructorId: $instructorId) {
                instructorId
                courses { id }
                enrollmentCountsByCourseId { courseId count }
                statusCountsByCourseId { courseId status { active completed } }
                assignmentCountsByCourseId { courseId count }
                submissionCountsByCourseId { courseId count }
              }
            }
            """;

        // -------- Act --------
        GraphQlTester.Response res = graphQlTester.document(query)
                .variable("instructorId", String.valueOf(instructorId))
                .execute();

        // -------- Assert --------
        res.path("data.instructorCourseSummary.instructorId")
                .entity(String.class)
                .isEqualTo(String.valueOf(instructorId));

        // enrollment counts
        var enrollCounts = res.path("data.instructorCourseSummary.enrollmentCountsByCourseId")
                .entityList(CourseCountEntry.class)
                .get();

        assertThat(enrollCounts)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c1Id)) && e.count == 2)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c2Id)) && e.count == 1);

        // status counts
        var statusCounts = res.path("data.instructorCourseSummary.statusCountsByCourseId")
                .entityList(CourseStatusCountEntry.class)
                .get();

        assertThat(statusCounts)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c1Id)) && e.status.active == 1 && e.status.completed == 1)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c2Id)) && e.status.active == 1 && e.status.completed == 0);

        // assignment counts
        var assignmentCounts = res.path("data.instructorCourseSummary.assignmentCountsByCourseId")
                .entityList(CourseCountEntry.class)
                .get();

        assertThat(assignmentCounts)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c1Id)) && e.count == 3)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c2Id)) && e.count == 1);

        // submission counts
        var submissionCounts = res.path("data.instructorCourseSummary.submissionCountsByCourseId")
                .entityList(CourseCountEntry.class)
                .get();

        assertThat(submissionCounts)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c1Id)) && e.count == 4)
                .anyMatch(e -> e.courseId.equals(String.valueOf(c2Id)) && e.count == 1);
    }

    // ----- helpers -----

    private Enrollment enrollment(User student, Course course, EnrollmentStatus status) {
        Enrollment e = new Enrollment();
        e.setStudent(student);
        e.setCourse(course);
        e.setStatus(status);
        e.setEnrolledAt(OffsetDateTime.now(clock));
        return e;
    }

    private Lesson lesson(Course c, String title, int position) {
        Lesson l = new Lesson();
        l.setCourse(c);
        l.setTitle(title);
        l.setPosition(position);
        return l;
    }

    private Assignment assignment(String title, String description, OffsetDateTime dueDate, int maxPoints, Lesson lesson) {
        Assignment a = new Assignment();
        a.setTitle(title);
        a.setDescription(description);
        a.setMaxPoints(maxPoints);
        a.setLesson(lesson);
        a.setDueDate(dueDate);
        return a;
    }

    private Submission submission(User student, Assignment assignment) {
        Submission s = new Submission();
        s.setStudent(student);
        s.setAssignment(assignment);
        s.setSubmittedAt(OffsetDateTime.now(clock));
        return s;
    }

    // ----- GraphQlTester DTOs (Strings wie im anderen Test) -----

    static class CourseCountEntry {
        public String courseId;
        public int count;
    }

    static class CourseStatusCountEntry {
        public String courseId;
        public Status status;

        static class Status {
            public int active;
            public int completed;
        }
    }
}