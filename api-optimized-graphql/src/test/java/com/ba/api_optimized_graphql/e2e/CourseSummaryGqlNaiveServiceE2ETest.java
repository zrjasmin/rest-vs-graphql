package com.ba.api_optimized_graphql.e2e;

import com.ba.core.model.*;


import com.ba.core.repository.jpa.*;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.transaction.annotation.Transactional;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("naive")

class CourseSummaryGqlNaiveServiceE2ETest {

    @LocalServerPort
    int port;

    @Autowired
    Environment env;


    @Autowired
    org.springframework.test.web.reactive.server.WebTestClient webTestClient;

    org.springframework.graphql.test.tester.HttpGraphQlTester graphQlTester;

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
    }



    @BeforeEach
    void setup() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port + "/graphql")   // << WICHTIG
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();

        this.graphQlTester = HttpGraphQlTester.create(client);
    }

    @Test
    void prints_profiles() {
        System.out.println("Active profiles: " + String.join(",", env.getActiveProfiles()));
    }

    @Test
    void graphql_up() {
        graphQlTester.document("query { __typename }")
                .execute()
                .path("__typename").hasValue();
    }

    // --- Repos zum Seeden (an deine Repos anpassen) ---
    @Autowired UserRepository userRepository;
    @Autowired CourseRepository courseRepo;
    @Autowired EnrollmentRepository enrollmentRepo;
    @Autowired LessonRepository lessonRepo;
    @Autowired AssignmentRepository assignmentRepo;
    @Autowired SubmissionRepository submissionRepo;


    @Test
    void courseSummaryOptimized_e2e_returns_counts_per_course() {
        // ---------- Seed ----------
        User i1 = userRepository.save(new User(/* name */ "Prof A", /* email */ "a@uni.de", Role.INSTRUCTOR));

        Course c1 = courseRepo.save(new Course(/* title */ "C1", /* desc */ "d1", /* instructor */ i1, "Beginner"));
        Course c2 = courseRepo.save(new Course("C2", "d2", i1, "Beginner"));

        User s1 = userRepository.save(new User("S1", "s1@mail.de", Role.STUDENT));
        User s2 = userRepository.save(new User("S2", "s2@mail.de", Role.STUDENT));
        User s3 = userRepository.save(new User("S3", "s3@mail.de", Role.STUDENT));

        // enrollments:
        // c1: 2 enrollments (1 active, 1 completed)
        // c2: 1 enrollment (1 active, 0 completed)
        enrollmentRepo.save(new Enrollment(s1, c1, EnrollmentStatus.ACTIVE));
        enrollmentRepo.save(new Enrollment(s2, c1, EnrollmentStatus.COMPLETED));
        enrollmentRepo.save(new Enrollment(s3, c2, EnrollmentStatus.ACTIVE));

        // assignments:
        // c1: 3 assignments, c2: 1 assignment
        Lesson c1l1 = lessonRepo.save(new Lesson("L1", 1, "content" ,c1));
        Lesson c1l2 = lessonRepo.save(new Lesson("L2",2, "content",c1 ));
        Lesson c2l1 = lessonRepo.save(new Lesson("L1", 1, "content",c2 ));

        Assignment a1 = assignmentRepo.save(new Assignment( "A1", "desc", OffsetDateTime.now(), 100, c1l1));
        Assignment a2 = assignmentRepo.save(new Assignment( "A2", "desc", OffsetDateTime.now(), 100,c1l1 ));
        Assignment a3 = assignmentRepo.save(new Assignment( "A3", "desc", OffsetDateTime.now(), 100,c1l2 ));
        Assignment a4 = assignmentRepo.save(new Assignment( "A4", "desc", OffsetDateTime.now(), 100,c2l1));

        // submissions:
        // c1: 2 submissions, c2: 1 submission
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

        // ---------- GraphQL ----------
        String query = """
            query($instructorId: ID!) {
              courseSummaryOptimized(instructorId: $instructorId) {
                instructorId
                courses { id title }
                enrollmentCountsByCourse { courseId count }
                statusCountsByCourse { courseId statusCount { active completed } }
                assignmentCountsByCourse { courseId count }
                submissionCountsByCourse { courseId count }
              }
            }
            """;

        GraphQlTester.Response res = graphQlTester.document(query)
                .variable("instructorId", String.valueOf(instructorId))
                .execute();

        // ---------- Assertions (E2E: Resolver->Service->DB) ----------
        res.path("courseSummaryOptimized.instructorId").hasValue();

        // Kurse vorhanden
        List<String> courseIds = res.path("courseSummaryOptimized.courses[*].id").entityList(String.class).get();
        assertThat(courseIds).contains(String.valueOf(c1.getId()), String.valueOf(c2.getId()));

        // enrollmentCountsByCourse
        res.path("courseSummaryOptimized.enrollmentCountsByCourse")
                .entityList(CourseCount.class)
                .satisfies(list -> {
                    assertThat(list).contains(
                            new CourseCount(String.valueOf(c1.getId()), 2),
                            new CourseCount(String.valueOf(c2.getId()), 1)
                    );
                });

        // statusCountsByCourse
        res.path("courseSummaryOptimized.statusCountsByCourse")
                .entityList(CourseStatusCount.class)
                .satisfies(list -> {
                    assertThat(list).contains(
                            new CourseStatusCount(String.valueOf(c1.getId()), new StatusCount(1, 1)),
                            new CourseStatusCount(String.valueOf(c2.getId()), new StatusCount(1, 0))
                    );
                });

        // assignmentCountsByCourse
        res.path("courseSummaryOptimized.assignmentCountsByCourse")
                .entityList(CourseCount.class)
                .satisfies(list -> {
                    assertThat(list).contains(
                            new CourseCount(String.valueOf(c1.getId()), 3),
                            new CourseCount(String.valueOf(c2.getId()), 1)
                    );
                });

        // submissionCountsByCourse
        res.path("courseSummaryOptimized.submissionCountsByCourse")
                .entityList(CourseCount.class)
                .satisfies(list -> {
                    assertThat(list).contains(
                            new CourseCount(String.valueOf(c1.getId()), 2),
                            new CourseCount(String.valueOf(c2.getId()), 1)
                    );
                });
    }

    // ---------- Kleine DTOs für GraphQlTester-Mapping ----------
    // (IDs sind in GraphQL oft Strings, daher hier String)
    record CourseCount(String courseId, int count) {}
    record StatusCount(int active, int completed) {}
    record CourseStatusCount(String courseId, StatusCount statusCount) {}
}