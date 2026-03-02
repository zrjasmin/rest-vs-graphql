package com.ba.api_optimized_graphql.e2e;

import com.ba.core.model.*;
import com.ba.core.repository.jpa.*;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.http.MediaType;


import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;


import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("optimized")
public class CourseOverviewGqlOptimizedServiceE2ETest {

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
        r.add("logging.level.org.springframework.graphql", () -> "DEBUG");
        r.add("logging.level.graphql", () -> "DEBUG");
        r.add("logging.level.com.ba", () -> "DEBUG");
        r.add("logging.level.org.hibernate.SQL", () -> "DEBUG");
    }

    @BeforeEach
    void setup() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port + "/graphql")
                .responseTimeout(java.time.Duration.ofSeconds(20))
                .build();

        this.graphQlTester = HttpGraphQlTester.create(client);
    }

    @PostConstruct
    void log() {
        System.out.println("ACTIVE PROFILES=" + Arrays.toString(env.getActiveProfiles()));
    }

    @Test
    void graphql_up() {
        graphQlTester.document("query { __typename }")
                .execute()
                .path("__typename").hasValue();
    }

    @Autowired ApplicationContext ctx;



    @Test
    void dataloader_registrar_is_loaded() {
        var beans = ctx.getBeansOfType(org.springframework.graphql.execution.DataLoaderRegistrar.class);
        System.out.println("DataLoaderRegistrar beans: " + beans.keySet());
        assertThat(beans).isNotEmpty();
    }

    @Autowired
    UserRepository userRepository;
    @Autowired
    CourseRepository courseRepo;
    @Autowired
    EnrollmentRepository enrollmentRepo;
    @Autowired
    LessonRepository lessonRepo;
    @Autowired
    AssignmentRepository assignmentRepo;
    @Autowired SubmissionRepository submissionRepo;






    @Test
    void courseOverview_e2e_returnsExpectedData() throws Exception {
        var base = OffsetDateTime.now().plusDays(1);

        // ---- seed ----
        User instructor = persistUser("Instructor", "inst@test.com", Role.INSTRUCTOR);
        User student = persistUser("Student", "stud@test.com", Role.STUDENT);

        Course course = persistCourse("Course A", instructor);
        persistEnrollment(course, student);

        Lesson l1 = persistLesson("Lesson 1", course, 1);
        Lesson l2 = persistLesson("Lesson 2", course, 2);

        Assignment a1 = persistAssignment("A1", l1, base.plusDays(1));
        persistAssignment("A2", l1,base.plusDays(3));
        Assignment a3 = persistAssignment("A3", l2, base.plusDays(5));

        persistSubmission(a1, student);
        persistSubmission(a3, student);

        System.out.println("studentId=" + student.getId() + " courseId=" + course.getId());
        System.out.println("enrollments count=" + enrollmentRepo.count());
        enrollmentRepo.findAll().forEach(e ->
                System.out.println("enrollment: student=" + e.getStudent().getId() +
                        " course=" + e.getCourse().getId() +
                        " status=" + e.getStatus())
        );

        userRepository.flush();
        courseRepo.flush();
        enrollmentRepo.flush();
        lessonRepo.flush();
        assignmentRepo.flush();
        submissionRepo.flush();

        long studentId = student.getId();
        long courseId = course.getId();

        // ---- GraphQL request ----
        String query = """
                query($studentId: ID!, $courseId: ID!) {
                  courseOverviewOptimized(studentId: $studentId, courseId: $courseId) {
                    course { id title }
                    enrollmentStatus
                    progress { submitted total progress }
                    lessons { id title position }
                    assignmentCountsByLesson { lessonId count }
                    nextAssignment { id title dueDate daysLeft }
                  }
                }
                """;

        GraphQlTester.Response res = graphQlTester.document(query)
                .variable("studentId", String.valueOf(studentId))
                .variable("courseId", String.valueOf(courseId))
                .execute();

        // course
        res.path("data.courseOverviewOptimized.course.id")
                .entity(String.class)
                .isEqualTo(String.valueOf(course.getId()));

        res.path("data.courseOverviewOptimized.course.title")
                .entity(String.class)
                .isEqualTo("Course A");

// enrollment
        res.path("data.courseOverviewOptimized.enrollmentStatus")
                .entity(String.class)
                .isEqualTo("ACTIVE");

// progress
        int submitted = res.path("data.courseOverviewOptimized.progress.submitted").entity(Integer.class).get();
        int total     = res.path("data.courseOverviewOptimized.progress.total").entity(Integer.class).get();
        Integer prog  = res.path("data.courseOverviewOptimized.progress.progress").entity(Integer.class).get();

        assertThat(submitted).isEqualTo(2);
        assertThat(total).isEqualTo(3);
        assertThat(prog).isNotNull(); // oder genauer: isBetween(0, 100)

// lessons ordered
        List<String> lessonIds = res.path("data.courseOverviewOptimized.lessons[*].id")
                .entityList(String.class)
                .get();
        assertThat(lessonIds).hasSize(2);
        assertThat(lessonIds.get(0)).isEqualTo(String.valueOf(l1.getId()));
        assertThat(lessonIds.get(1)).isEqualTo(String.valueOf(l2.getId()));

        int pos0 = res.path("data.courseOverviewOptimized.lessons[0].position").entity(Integer.class).get();
        int pos1 = res.path("data.courseOverviewOptimized.lessons[1].position").entity(Integer.class).get();
        assertThat(pos0).isEqualTo(1);
        assertThat(pos1).isEqualTo(2);

// assignmentCountsByLesson: Reihenfolge egal → als Liste mappen und dann prüfen
        record LessonCount(String lessonId, int count) {}

        var counts = res.path("data.courseOverviewOptimized.assignmentCountsByLesson")
                .entityList(LessonCount.class)
                .get();


        assertThat(counts)
                .extracting(LessonCount::lessonId)
                .contains(String.valueOf(l1.getId()), String.valueOf(l2.getId()));

        int c1 = counts.stream()
                .filter(x -> x.lessonId().equals(String.valueOf(l1.getId())))
                .findFirst().orElseThrow().count();
        int c2 = counts.stream()
                .filter(x -> x.lessonId().equals(String.valueOf(l2.getId())))
                .findFirst().orElseThrow().count();

        assertThat(c1).isEqualTo(2);
        assertThat(c2).isEqualTo(1);


        res.path("data.courseOverviewOptimized.nextAssignment.id")
                .entity(String.class)
                .isEqualTo(String.valueOf(a1.getId()));

        res.path("data.courseOverviewOptimized.nextAssignment.title")
                .entity(String.class)
                .isEqualTo("A1");

        res.path("data.courseOverviewOptimized.nextAssignment.dueDate")
                .entity(String.class)
                .satisfies(s -> assertThat(s).isNotBlank());

        Integer daysLeft = res.path("data.courseOverviewOptimized.nextAssignment.daysLeft")
                .entity(Integer.class)
                .get();

        assertThat(daysLeft).isGreaterThanOrEqualTo(0);

    }

    // --------------------
    // Helpers (an deine Entities anpassen)
    // --------------------

    private User persistUser(String name, String email, Role role) {
        User u = new User(name, email, role);
        return userRepository.saveAndFlush(u);

    }

    private Course persistCourse(String title, User instructor) {
        Course c = new Course(title, "desc", instructor, "beginner");


        return courseRepo.saveAndFlush(c);
    }

    private Lesson persistLesson(String title, Course course, int position) {
        Lesson l = new Lesson(title, position, "content", course);
        return lessonRepo.saveAndFlush(l);

    }

    private Assignment persistAssignment(String title, Lesson lesson, OffsetDateTime dueDate) {
        Assignment a = new Assignment(title, "desc", dueDate, 100, lesson);
        return assignmentRepo.saveAndFlush(a);
    }

    private Enrollment persistEnrollment(Course course, User student) {
        Enrollment e = new Enrollment(student, course, EnrollmentStatus.ACTIVE);
        return enrollmentRepo.saveAndFlush(e);

    }

    private Submission persistSubmission(Assignment assignment, User student) {
        Submission s = new Submission(assignment, student, OffsetDateTime.now().plusHours(1), 70,OffsetDateTime.now().plusHours(5) );

        return submissionRepo.saveAndFlush(s);
    }
}
