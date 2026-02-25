package com.ba.api_standard.testcase;

import com.ba.api_standard.config.ApiStandardJpaTestConfig;
import com.ba.core.model.*;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ApiStandardJpaTestConfig.class)
class InstructorCourseSummaryTestCaseTest {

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


    @Autowired
    EntityManager em;

    @Autowired InstructorCourseSummaryTestCase sut;


    // ---------- helpers ----------
    private User persistUser(Role role, String name) {
        User u = new User();
        u.setRole(role);
        u.setName(name);
        u.setEmail(name.toLowerCase().replace(" ", ".") + "@test.local");
        em.persist(u);
        return u;
    }

    private Course persistCourse(User instructor, String title) {
        Course c = new Course();
        c.setInstructor(instructor);
        c.setTitle(title);
        c.setDescription("desc");
        em.persist(c);
        return c;
    }

    private Lesson persistLesson(Course course, String title, int position) {
        Lesson l = new Lesson();
        l.setCourse(course);
        l.setTitle(title);
        l.setPosition(position);
        em.persist(l);
        return l;
    }

    private Assignment persistAssignment(Lesson lesson, String title) {
        Assignment a = new Assignment();
        a.setLesson(lesson);
        a.setTitle(title);
        a.setDueDate(OffsetDateTime.now().plusDays(7));
        em.persist(a);
        return a;
    }

    private Enrollment persistEnrollment(User student, Course course, EnrollmentStatus status) {
        Enrollment e = new Enrollment();
        e.setStudent(student);
        e.setCourse(course);
        e.setStatus(status);
        e.setEnrolledAt(OffsetDateTime.now());
        em.persist(e);
        return e;
    }

    private Submission persistSubmission(User student, Assignment assignment) {
        Submission s = new Submission();
        s.setStudent(student);
        s.setAssignment(assignment);
        s.setSubmittedAt(OffsetDateTime.now());
        em.persist(s);
        return s;
    }

    @Test
    void getSummary_returnsEmptyIfInstructorHasNoCourses() {
        // Arrange
        User instructor = persistUser(Role.INSTRUCTOR, "Instructor");

        em.flush();
        em.clear();

        // Act
        InstructorCourseSummaryResult res = sut.getSummary(instructor.getId());

        // Assert
        assertThat(res.instructorId()).isEqualTo(instructor.getId());
        assertThat(res.courses()).isEmpty();
        assertThat(res.enrollmentCountsByCourseId()).isEmpty();
        assertThat(res.statusCountsByCourseId()).isEmpty();
        assertThat(res.assignmentCountsByCourseId()).isEmpty();
        assertThat(res.submissionCountsByCourseId()).isEmpty();
    }

    @Test
    void getSummary_returnsCountsPerCourse() {
        // Arrange
        User instructor = persistUser(Role.INSTRUCTOR, "Instructor");

        Course c1 = persistCourse(instructor, "Course 1");
        Course c2 = persistCourse(instructor, "Course 2");

        // Lessons + Assignments
        Lesson c1l1 = persistLesson(c1, "C1-L1", 1);
        Lesson c2l1 = persistLesson(c2, "C2-L1", 1);

        Assignment c1a1 = persistAssignment(c1l1, "C1-A1");
        Assignment c1a2 = persistAssignment(c1l1, "C1-A2");
        Assignment c2a1 = persistAssignment(c2l1, "C2-A1");

        // Enrollments:
        // c1: ACTIVE=2, COMPLETED=1  -> total=3
        // c2: ACTIVE=0, COMPLETED=1  -> total=1
        User s1 = persistUser(Role.STUDENT, "S1");
        User s2 = persistUser(Role.STUDENT, "S2");
        User s3 = persistUser(Role.STUDENT, "S3");
        User s4 = persistUser(Role.STUDENT, "S4");

        persistEnrollment(s1, c1, EnrollmentStatus.ACTIVE);
        persistEnrollment(s2, c1, EnrollmentStatus.ACTIVE);
        persistEnrollment(s3, c1, EnrollmentStatus.COMPLETED);

        persistEnrollment(s4, c2, EnrollmentStatus.COMPLETED);

        // Submissions:
        // c1: 2 submissions (für verschiedene assignments)
        // c2: 1 submission
        persistSubmission(s1, c1a1);
        persistSubmission(s1, c1a2);
        persistSubmission(s4, c2a1);

        em.flush();
        em.clear();

        // Act
        InstructorCourseSummaryResult res = sut.getSummary(instructor.getId());

        // Assert: courses enthalten beide
        assertThat(res.courses()).hasSize(2);
        assertThat(res.courses()).extracting(Course::getTitle)
                .containsExactlyInAnyOrder("Course 1", "Course 2");

        // enrollment counts
        assertThat(res.enrollmentCountsByCourseId().get(c1.getId())).isEqualTo(3);
        assertThat(res.enrollmentCountsByCourseId().get(c2.getId())).isEqualTo(1);

        // status counts
        var c1status = res.statusCountsByCourseId().get(c1.getId());
        assertThat(c1status.active()).isEqualTo(2);
        assertThat(c1status.completed()).isEqualTo(1);

        var c2status = res.statusCountsByCourseId().get(c2.getId());
        assertThat(c2status.active()).isEqualTo(0);
        assertThat(c2status.completed()).isEqualTo(1);

        // assignment counts
        assertThat(res.assignmentCountsByCourseId().get(c1.getId())).isEqualTo(2);
        assertThat(res.assignmentCountsByCourseId().get(c2.getId())).isEqualTo(1);

        // submission counts
        assertThat(res.submissionCountsByCourseId().get(c1.getId())).isEqualTo(2);
        assertThat(res.submissionCountsByCourseId().get(c2.getId())).isEqualTo(1);
    }






}
