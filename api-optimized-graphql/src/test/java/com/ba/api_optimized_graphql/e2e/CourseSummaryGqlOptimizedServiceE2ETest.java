package com.ba.api_optimized_graphql.e2e;

import com.ba.core.model.*;
import com.ba.core.repository.jpa.*;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;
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

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("optimized")
class CourseSummaryGqlOptimizedServiceE2ETest {

    @LocalServerPort
    int port;

    @Autowired
    Environment env;

    HttpGraphQlTester graphQlTester;

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        r.add("spring.flyway.enabled", () -> "true");

        // ✅ fürs SQL-Counting
        r.add("spring.jpa.properties.hibernate.generate_statistics", () -> "true");
    }

    @BeforeEach
    void setupClient() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port + "/graphql")
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();

        this.graphQlTester = HttpGraphQlTester.create(client);
    }

    // --- Repos zum Seeden (an deine Repos anpassen) ---
    @Autowired UserRepository userRepository;
    @Autowired CourseRepository courseRepo;
    @Autowired EnrollmentRepository enrollmentRepo;
    @Autowired LessonRepository lessonRepo;
    @Autowired AssignmentRepository assignmentRepo;
    @Autowired SubmissionRepository submissionRepo;

    @Autowired EntityManagerFactory emf;

    @BeforeEach
    void cleanDb() {
        // WICHTIG bei HTTP-E2E: Test-@Transactional rollt dir das nicht zuverlässig zurück
        submissionRepo.deleteAll();
        assignmentRepo.deleteAll();
        lessonRepo.deleteAll();
        enrollmentRepo.deleteAll();
        courseRepo.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void courseSummaryOptimized_measures_sql_statements_and_returns_expected_data() {
        // ---------- Seed ----------
        User i1 = userRepository.save(new User("Prof A", "a@uni.de", Role.INSTRUCTOR));

        Course c1 = courseRepo.save(new Course("C1", "d1", i1, "Beginner"));
        Course c2 = courseRepo.save(new Course("C2", "d2", i1, "Beginner"));

        User s1 = userRepository.save(new User("S1", "s1@mail.de", Role.STUDENT));
        User s2 = userRepository.save(new User("S2", "s2@mail.de", Role.STUDENT));
        User s3 = userRepository.save(new User("S3", "s3@mail.de", Role.STUDENT));

        enrollmentRepo.save(new Enrollment(s1, c1, EnrollmentStatus.ACTIVE));
        enrollmentRepo.save(new Enrollment(s2, c1, EnrollmentStatus.COMPLETED));
        enrollmentRepo.save(new Enrollment(s3, c2, EnrollmentStatus.ACTIVE));

        Lesson c1l1 = lessonRepo.save(new Lesson("L1", 1, "content", c1));
        Lesson c1l2 = lessonRepo.save(new Lesson("L2", 2, "content", c1));
        Lesson c2l1 = lessonRepo.save(new Lesson("L1", 1, "content", c2));

        Assignment a1 = assignmentRepo.save(new Assignment("A1", "desc", OffsetDateTime.now(), 100, c1l1));
        Assignment a2 = assignmentRepo.save(new Assignment("A2", "desc", OffsetDateTime.now(), 100, c1l1));
        Assignment a3 = assignmentRepo.save(new Assignment("A3", "desc", OffsetDateTime.now(), 100, c1l2));
        Assignment a4 = assignmentRepo.save(new Assignment("A4", "desc", OffsetDateTime.now(), 100, c2l1));

        submissionRepo.save(new Submission(a1, s1, OffsetDateTime.now().plusHours(1), 90, OffsetDateTime.now().plusDays(1)));
        submissionRepo.save(new Submission(a2, s2, OffsetDateTime.now().plusHours(1), 90, OffsetDateTime.now().plusDays(1)));
        submissionRepo.save(new Submission(a4, s3, OffsetDateTime.now().plusHours(1), 90, OffsetDateTime.now().plusDays(1)));

        userRepository.flush();
        courseRepo.flush();
        enrollmentRepo.flush();
        lessonRepo.flush();
        assignmentRepo.flush();
        submissionRepo.flush();

        long instructorId = i1.getId();

        // ---------- GraphQL (minimal für saubere SQL-Messung) ----------
        String query = """
            query($instructorId: ID!) {
              courseSummaryOptimized(instructorId: $instructorId) {
                instructorId
                courses { id } 
                enrollmentCountsByCourse { courseId count }
                statusCountsByCourse { courseId statusCount { active completed } }
                assignmentCountsByCourse { courseId count }
                submissionCountsByCourse { courseId count }
              }
            }
            """;

        // ---------- SQL zählen ----------
        var stats = emf.unwrap(SessionFactory.class).getStatistics();

        // Warmup (damit first-call overhead nicht in die Messung fällt)
        graphQlTester.document("query { __typename }").execute();

        stats.clear(); // ✅ ab hier zählen wir

        GraphQlTester.Response res = graphQlTester.document(query)
                .variable("instructorId", instructorId) // ID! -> Long ist ok
                .execute();

        long sqlStatements = stats.getPrepareStatementCount();
        System.out.println("Active profiles: " + String.join(",", env.getActiveProfiles()));
        System.out.println("OPTIMIZED SQL statements: " + sqlStatements);

        // ---------- Assertions: Daten korrekt ----------
        res.path("courseSummaryOptimized.instructorId").entity(String.class)
                .isEqualTo(String.valueOf(instructorId));

        List<String> courseIds = res.path("courseSummaryOptimized.courses[*].id")
                .entityList(String.class).get();
        assertThat(courseIds).contains(String.valueOf(c1.getId()), String.valueOf(c2.getId()));

        // enrollmentCounts
        res.path("courseSummaryOptimized.enrollmentCountsByCourse")
                .entityList(CourseCount.class)
                .satisfies(list -> assertThat(list).contains(
                        new CourseCount(String.valueOf(c1.getId()), 2),
                        new CourseCount(String.valueOf(c2.getId()), 1)
                ));

        // statusCounts
        res.path("courseSummaryOptimized.statusCountsByCourse")
                .entityList(CourseStatusCount.class)
                .satisfies(list -> assertThat(list).contains(
                        new CourseStatusCount(String.valueOf(c1.getId()), new StatusCount(1, 1)),
                        new CourseStatusCount(String.valueOf(c2.getId()), new StatusCount(1, 0))
                ));

        // assignmentCounts
        res.path("courseSummaryOptimized.assignmentCountsByCourse")
                .entityList(CourseCount.class)
                .satisfies(list -> assertThat(list).contains(
                        new CourseCount(String.valueOf(c1.getId()), 3),
                        new CourseCount(String.valueOf(c2.getId()), 1)
                ));

        // submissionCounts
        res.path("courseSummaryOptimized.submissionCountsByCourse")
                .entityList(CourseCount.class)
                .satisfies(list -> assertThat(list).contains(
                        new CourseCount(String.valueOf(c1.getId()), 2),
                        new CourseCount(String.valueOf(c2.getId()), 1)
                ));

        // ---------- Assertions: “batched” (Schwelle anpassen an dein Projekt) ----------
        // Erwartung: konstant wenige Queries. Exakte Zahl ist je nach Implementation unterschiedlich.
        assertThat(sqlStatements)
                .as("Optimized should execute only a small, near-constant number of SQL statements")
                .isLessThanOrEqualTo(10);
    }

    // DTOs fürs GraphQlTester-Mapping
    record CourseCount(String courseId, int count) {}
    record StatusCount(int active, int completed) {}
    record CourseStatusCount(String courseId, StatusCount statusCount) {}
}