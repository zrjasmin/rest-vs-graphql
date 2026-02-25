package com.ba.api_standard.testcase;

import com.ba.api_standard.config.ApiStandardJpaTestConfig;
import com.ba.core.model.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ApiStandardJpaTestConfig.class)
public class CourseOverviewTestCaseTest {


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


    @Autowired EntityManager em;

    @Autowired CourseOverviewTestCase sut;

    // --- helpers ---
    private User persistUser(Role role, String name) {
        User u = new User();
        u.setRole(role);
        u.setName(name);
        u.setEmail(name.toLowerCase() + "@test.local");
        em.persist(u);
        return u;
    }

    private Course persistCourse(User instructor) {
        Course c = new Course();
        c.setInstructor(instructor);
        c.setTitle("Course 1");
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

    private Assignment persistAssignment(Lesson lesson, String title, OffsetDateTime dueDate) {
        Assignment a = new Assignment();
        a.setLesson(lesson);
        a.setTitle(title);
        a.setDueDate(dueDate);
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
    void getCourseOverview_returnsCountsAndSortedLessons_andSubmittedCountWhenEnrolled() {
        // Arrange
        User instructor = persistUser(Role.INSTRUCTOR, "Instructor");
        User student = persistUser(Role.STUDENT, "Student");

        Course course = persistCourse(instructor);

        // bewusst unsortiert persistieren
        Lesson l2 = persistLesson(course, "L2", 2);
        Lesson l1 = persistLesson(course, "L1", 1);

        OffsetDateTime now = OffsetDateTime.now();

        Assignment a11 = persistAssignment(l1, "A11", now.plusDays(1));
        persistAssignment(l1, "A12", now.plusDays(2));
        Assignment a21 = persistAssignment(l2, "A21", now.plusDays(3));

        persistEnrollment(student, course, EnrollmentStatus.ACTIVE);

        persistSubmission(student, a11);
        persistSubmission(student, a21);

        em.flush();
        em.clear();

        // Act
        var res = sut.getCourseOverview(course.getId(), student.getId());

        // Assert
        assertThat(res.course().getTitle()).isEqualTo("Course 1");
        assertThat(res.course().getInstructor().getName()).isEqualTo("Instructor");

        assertThat(res.enrollmentStatus()).isEqualTo(EnrollmentStatus.ACTIVE);

        // Lessons müssen sortiert sein (position ASC)
        assertThat(res.lessons()).extracting(Lesson::getTitle).containsExactly("L1", "L2");

        // Counts pro LessonId
        assertThat(res.assignmentCountsByLessonId().get(l1.getId())).isEqualTo(2);
        assertThat(res.assignmentCountsByLessonId().get(l2.getId())).isEqualTo(1);

        // Progress: 2 submitted / 3 total => 66.67% => round => 67
        assertEquals(2, res.progress().submitted());
        assertEquals(3, res.progress().total());
        assertEquals(67, res.progress().progress());
    }

    @Test
    void getCourseOverview_whenNotEnrolled_setsSubmittedToZero() {
        // Arrange
        User instructor = persistUser(Role.INSTRUCTOR, "Instructor");
        User student = persistUser(Role.STUDENT, "Student");

        Course course = persistCourse(instructor);
        Lesson l1 = persistLesson(course, "L1", 1);

        persistAssignment(l1, "A1", OffsetDateTime.now().plusDays(1));

        em.flush();
        em.clear();

        // Act
        var res = sut.getCourseOverview(course.getId(), student.getId());

        // Assert
        assertThat(res.enrollmentStatus()).isEqualTo(EnrollmentStatus.NONE);
        assertEquals(0, res.progress().submitted());
        assertEquals(1, res.progress().total());
        assertEquals(0, res.progress().progress());
    }

}
