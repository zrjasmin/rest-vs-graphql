package com.ba.api_optimized_graphql.service;

import com.ba.core.exception.NotFoundException;
import com.ba.core.model.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import jakarta.persistence.PersistenceContext;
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

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("naive")
@ComponentScan(basePackages = {
        "com.ba.api_optimized_graphql.persistence.naive",
        "com.ba.api_optimized_graphql.persistence.optimized"
})
@Import(CourseOverviewGqlService.class)
public class CourseOverviewGqlServiceTest {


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
    CourseOverviewGqlService service;

    @Test
    void getCourse_returnsCourse_whenExists() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        Course course = persistCourse("Course A", instructor);

        em.flush();
        em.clear();

        // when
        Course res = service.getCourse(course.getId());

        // then
        assertThat(res.getId()).isEqualTo(course.getId());
        assertThat(res.getTitle()).isEqualTo("Course A");
    }

    @Test
    void getCourse_throwsNotFound_whenMissing() {
        assertThatThrownBy(() -> service.getCourse(999_999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Course not found");
    }

    @Test
    void getEnrollmentStatus_returnsStatus_whenEnrollmentExists() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        User student = persistUser("student","stud@test.com", Role.STUDENT);
        Course course = persistCourse("Course A", instructor);

        persistEnrollment(course, student, EnrollmentStatus.ACTIVE);

        em.flush();
        em.clear();

        // when
        EnrollmentStatus status = service.getEnrollmentStatus(student.getId(), course.getId() );

        // then
        assertThat(status).isEqualTo(EnrollmentStatus.ACTIVE);
    }

    @Test
    void getEnrollmentStatus_throwsNotFound_whenEnrollmentMissing() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        User student = persistUser("student","stud@test.com", Role.STUDENT);
        Course course = persistCourse("Course A", instructor);

        em.flush();
        em.clear();

        // when/then
        assertThatThrownBy(() -> service.getEnrollmentStatus(course.getId(), student.getId()))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Enrollment not found");
    }

    @Test
    void getLessons_returnsLessonsOrderedByPositionAsc() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        Course course = persistCourse("Course A", instructor);

        Lesson l2 = persistLesson("L2", course, 2);
        Lesson l1 = persistLesson("L1", course, 1);
        Lesson l3 = persistLesson("L3", course, 3);

        em.flush();
        em.clear();

        // when
        List<Lesson> lessons = service.getLessons(course.getId());

        // then
        assertThat(lessons).extracting(Lesson::getId)
                .containsExactly(l1.getId(), l2.getId(), l3.getId());
    }

    @Test
    void getAssignmentCountsByLessonIds_returnsCounts() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        Course course = persistCourse("Course A", instructor);

        Lesson l1 = persistLesson("L1", course, 1);
        Lesson l2 = persistLesson("L2", course, 2);

        persistAssignment("A1", l1);
        persistAssignment("A2", l1);
        persistAssignment("B1", l2);

        em.flush();
        em.clear();

        // when
        Map<Long, Integer> counts = service.getAssignmentCountsByLessonIds(List.of(l1.getId(), l2.getId()));

        // then (robust gegen "missing key = 0")
        assertThat(counts.getOrDefault(l1.getId(), 0)).isEqualTo(2);
        assertThat(counts.getOrDefault(l2.getId(), 0)).isEqualTo(1);
    }

    @Test
    void getSubmittedCount_returnsSubmittedCountForStudentInCourse() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        User student1 = persistUser("student","stud1@test.com", Role.STUDENT);
        User student2 = persistUser("student","stud2@test.com", Role.STUDENT);

        Course course = persistCourse("Course A", instructor);
        Lesson lesson = persistLesson("L1", course, 1);

        Assignment a1 = persistAssignment("A1", lesson);
        Assignment a2 = persistAssignment("A2", lesson);

        // student1 submitted both
        persistSubmission(a1, student1);
        persistSubmission(a2, student1);

        // student2 submitted only one
        persistSubmission(a1, student2);

        em.flush();
        em.clear();

        // when
        int submitted1 = service.getSubmittedCount(student1.getId(), course.getId());
        int submitted2 = service.getSubmittedCount(student2.getId(), course.getId());

        // then
        assertThat(submitted1).isEqualTo(2);
        assertThat(submitted2).isEqualTo(1);
    }

    @Test
    void getTotalAssignmentsCount_returns0_whenCourseHasNoAssignments() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        Course course = persistCourse("Course A", instructor);

        em.flush();
        em.clear();

        // when
        int total = service.getTotalAssignmentsCount(course.getId());

        // then
        assertThat(total).isEqualTo(0);
    }

    @Test
    void getTotalAssignmentsCount_returnsTotal_whenAssignmentsExist() {
        // given
        User instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        Course course = persistCourse("Course A", instructor);

        Lesson lesson1 = persistLesson("L1", course, 1);
        Lesson lesson2 = persistLesson("L2", course, 2);

        persistAssignment("A1", lesson1);
        persistAssignment("A2", lesson1);
        persistAssignment("B1", lesson2);

        em.flush();
        em.clear();

        // when
        int total = service.getTotalAssignmentsCount(course.getId());

        // then
        assertThat(total).isEqualTo(3);
    }

    @Test
    void getNextAssignment_returnsEarliestFutureAssignment() {
        // given
        var instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        var course = persistCourse("Course A", instructor);

        var l1 = persistLesson("L1", course, 1);
        var l2 = persistLesson("L2", course, 2);

        var now = OffsetDateTime.now();

        var a1 = new Assignment();
        a1.setTitle("A1");
        a1.setLesson(l1);
        a1.setMaxPoints(100);
        a1.setDueDate(now.plusDays(3)); // earliest
        em.persist(a1);

        var a2 = new Assignment();
        a2.setTitle("A2");
        a2.setLesson(l1);
        a2.setMaxPoints(100);
        a2.setDueDate(now.plusDays(5));
        em.persist(a2);

        var a3 = new Assignment();
        a3.setTitle("B1");
        a3.setLesson(l2);
        a3.setMaxPoints(100);
        a3.setDueDate(now.plusDays(7));
        em.persist(a3);

        em.flush();
        em.clear();

        // when
        var next = service.getNextAssignment(course.getId());

        // then
        assertThat(next).isNotNull();
        assertThat(next.id()).isEqualTo(a1.getId());
        assertThat(next.title()).isEqualTo("A1");
        assertThat(next.dueDate()).isNotNull();
        assertThat(next.dueDate()).startsWith(a1.getDueDate().toLocalDate().toString());
        assertThat(next.daysLeft()).isGreaterThanOrEqualTo(0); // robust ohne Clock
    }

    @Test
    void getNextAssignment_returnsNull_whenNoFutureDueDates() {
        // given
        var instructor = persistUser("instructor","inst@test.com", Role.INSTRUCTOR);
        var course = persistCourse("Course A", instructor);

        var l1 = persistLesson("L1", course, 1);

        var past = OffsetDateTime.now().minusDays(2);

        var a1 = new Assignment();
        a1.setTitle("A1");
        a1.setLesson(l1);
        a1.setMaxPoints(100);
        a1.setDueDate(past);
        em.persist(a1);

        em.flush();
        em.clear();

        // when
        var next = service.getNextAssignment(course.getId());

        // then
        assertThat(next).isNull();
    }

    // ----------------------------------------------------------------------
    // Helpers: passe ggf. an (Builder/Konstruktor-only, NOT NULL Felder etc.)
    // ----------------------------------------------------------------------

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

    private Lesson persistLesson(String title, Course course, int position) {
        Lesson l = new Lesson();
        l.setTitle(title);
        l.setPosition(position);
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
