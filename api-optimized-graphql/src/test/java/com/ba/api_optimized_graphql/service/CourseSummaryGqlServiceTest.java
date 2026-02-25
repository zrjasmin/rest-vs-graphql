package com.ba.api_optimized_graphql.service;

import com.ba.core.model.*;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("naive")
@ComponentScan(basePackages = {
        "com.ba.api_optimized_graphql.persistence.naive",
        "com.ba.api_optimized_graphl.persistence.optimized"
})
@Import(CourseSummaryGqlService.class)
public class CourseSummaryGqlServiceTest {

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

    @PersistenceContext
    EntityManager em;

    @Autowired
    CourseSummaryGqlService service;

    // Testdaten (IDs nach persist verfügbar)
    private User instructor;
    private User student1;
    private User student2;

    private Course courseA;
    private Course courseB;

    @BeforeEach
    void seed() {
        // Wenn du ddl-auto=create nutzt, wird das Schema pro Kontext erzeugt.
        // In @BeforeEach müssen wir nur sauber neue Daten persistieren.
        // (Wenn dein Kontext zwischen Tests geteilt wird und Daten "stehen bleiben",
        //  dann kannst du hier vorher truncate machen – meistens aber nicht nötig,
        //  weil create beim Kontextstart sauber ist.)

        instructor = persistUser("Instructor","inst@x.test", Role.INSTRUCTOR);
        student1 = persistUser("Student1 ","stud1@x.test", Role.STUDENT);
        student2 = persistUser("Student2","stud2@x.test", Role.STUDENT);

        courseA = persistCourse("Course A", instructor);
        courseB = persistCourse("Course B", instructor);

        Lesson lessonA1 = persistLesson("Lesson A1", courseA);
        Lesson lessonB1 = persistLesson("Lesson B1", courseB);

        // Course A: 3 assignments, Course B: 1 assignment
        Assignment a1 = persistAssignment("A1", lessonA1);
        Assignment a2 = persistAssignment("A2", lessonA1);
        Assignment a3 = persistAssignment("A3", lessonA1);
        Assignment b1 = persistAssignment("B1", lessonB1);

        // Enrollments:
        // Course A: student1 ACTIVE, student2 COMPLETED  => total 2
        // Course B: student1 ACTIVE                      => total 1
        persistEnrollment(courseA, student1, EnrollmentStatus.ACTIVE);
        persistEnrollment(courseA, student2, EnrollmentStatus.COMPLETED);
        persistEnrollment(courseB, student1, EnrollmentStatus.ACTIVE);

        // Submissions:
        // Course A: 4 submissions, Course B: 1 submission
        persistSubmission(a1, student1);
        persistSubmission(a1, student2);
        persistSubmission(a2, student1);
        persistSubmission(a3, student1);
        persistSubmission(b1, student1);

        em.flush();
        em.clear();
    }


    @Test
    void getCourses_returnsEmpty_whenInstructorHasNoCourses() {
        // given
        User instructor = persistUser("Instructor","inst@test.com", Role.INSTRUCTOR);
        em.flush();
        em.clear();

        // when
        var res = service.getCourses(instructor.getId());

        // then
        assertThat(res).isEmpty();
    }

    @Test
    void methods_returnExpectedCounts_forCoursesOfInstructor() {
        // ---------- given ----------
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        User student1 = persistUser("student1","s1@test.com", Role.STUDENT);
        User student2 = persistUser("student2","s2@test.com", Role.STUDENT);

        Course courseA = persistCourse("Course A", instructor);
        Course courseB = persistCourse("Course B", instructor);

        Lesson lessonA1 = persistLesson("Lesson A1", courseA);
        Lesson lessonB1 = persistLesson("Lesson B1", courseB);

        // Assignments: A=3, B=1
        Assignment a1 = persistAssignment("A1", lessonA1);
        Assignment a2 = persistAssignment("A2", lessonA1);
        Assignment a3 = persistAssignment("A3", lessonA1);
        Assignment b1 = persistAssignment("B1", lessonB1);

        // Enrollments:
        // courseA: student1 ACTIVE, student2 COMPLETED => total 2 (active 1, completed 1)
        // courseB: student1 ACTIVE => total 1 (active 1, completed 0)
        persistEnrollment(courseA, student1, EnrollmentStatus.ACTIVE);
        persistEnrollment(courseA, student2, EnrollmentStatus.COMPLETED);
        persistEnrollment(courseB, student1, EnrollmentStatus.ACTIVE);

        // Submissions:
        // courseA: 2, courseB: 2
        persistSubmission(a1, student1);
        persistSubmission(a1, student2);
        persistSubmission(b1, student1);


        em.flush();
        em.clear();

        List<Long> courseIds = List.of(courseA.getId(), courseB.getId());

        // ---------- when ----------
        var courses = service.getCourses(instructor.getId());
        var enrollmentCounts = service.getEnrollmentCountsByCourseIds(courseIds);
        var statusCounts = service.getStatusCountsByCourseIds(courseIds);
        var assignmentCounts = service.getAssignmentCountsByCourseIds(courseIds);
        var submissionCounts = service.getSubmissionCountsByCourseIds(courseIds);


        // ---------- then ----------
        assertThat(courses).extracting(Course::getId)
                .containsExactlyInAnyOrder(courseA.getId(), courseB.getId());

        assertThat(enrollmentCounts)
                .containsEntry(courseA.getId(), 2)
                .containsEntry(courseB.getId(), 1);

        EnrollmentQueryRepository.StatusCount aStatus = statusCounts.get(courseA.getId());
        assertThat(aStatus).isNotNull();
        assertThat(aStatus.active()).isEqualTo(1);
        assertThat(aStatus.completed()).isEqualTo(1);

        EnrollmentQueryRepository.StatusCount bStatus = statusCounts.get(courseB.getId());
        assertThat(bStatus).isNotNull();
        assertThat(bStatus.active()).isEqualTo(1);
        assertThat(bStatus.completed()).isEqualTo(0);

        assertThat(assignmentCounts)
                .containsEntry(courseA.getId(), 3)
                .containsEntry(courseB.getId(), 1);

        System.out.println(submissionCounts);
        assertThat(submissionCounts)
                .containsEntry(courseA.getId(), 2)
                .containsEntry(courseB.getId(), 1);
    }



    // ---------- Helpers (passen an deine Entity-Konstruktoren/Builder an) ----------

    private User persistUser(String name, String email, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setRole(role);
        em.persist(u);
        return u;
    }

    private Course persistCourse(String title, User instructor) {
        Course c = new Course();
        c.setTitle(title);
        c.setInstructor(instructor);
        em.persist(c);
        return c;
    }

    private Lesson persistLesson(String title, Course course) {
        Lesson l = new Lesson();
        l.setTitle(title);
        l.setCourse(course);
        em.persist(l);
        return l;
    }

    private Assignment persistAssignment(String title, Lesson lesson) {
        Assignment a = new Assignment();
        a.setTitle(title);
        a.setLesson(lesson);
        a.setDueDate(OffsetDateTime.now().plusDays(5));
        a.setMaxPoints(100);
        em.persist(a);
        return a;
    }

    private Enrollment persistEnrollment(Course course, User student, EnrollmentStatus status) {
        Enrollment e = new Enrollment();
        e.setCourse(course);
        e.setStudent(student);
        e.setStatus(status);
        e.setEnrolledAt(OffsetDateTime.now());
        em.persist(e);
        return e;
    }

    private Submission persistSubmission(Assignment assignment, User student) {
        Submission s = new Submission();
        s.setAssignment(assignment);
        s.setStudent(student);
        s.setSubmittedAt(OffsetDateTime.now().plusHours(1));
        em.persist(s);
        return s;
    }
}
