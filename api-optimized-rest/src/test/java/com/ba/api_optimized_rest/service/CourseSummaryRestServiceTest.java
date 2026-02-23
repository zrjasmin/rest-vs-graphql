package com.ba.api_optimized_rest.service;

import com.ba.api_optimized_rest.dto.CourseSummaryResponse;
import com.ba.core.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.context.annotation.ComponentScan;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.persistence.EntityManager;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.*;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("naive")
@ComponentScan(basePackages = {
        "com.ba.api_optimized_rest.persistence.naive",
        "com.ba.api_optimized_rest.persistence.optimized"
})
@Import(CourseSummaryRestService.class)
class CourseSummaryRestServiceTest {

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

    @Autowired CourseSummaryRestService service;

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @Test
    void getSummary_returnsEmptyList_whenInstructorHasNoCourses() {
        // Arrange
        long instructorId = 999L;

        // Act
        CourseSummaryResponse res = service.getSummary(instructorId);

        // Assert
        assertThat(res.instructorId()).isEqualTo(instructorId);
        assertThat(res.courses()).isEmpty();
    }

    @Test
    void getSummary_returnsCountsPerCourse_forInstructorCourses() {
        // ---------- Arrange ----------
        // FIXE Zeitpunkte (damit nichts flaky ist)
        OffsetDateTime t1 = OffsetDateTime.parse("2026-02-01T10:00:00+01:00");
        OffsetDateTime t2 = OffsetDateTime.parse("2026-02-01T12:00:00+01:00");

        // Instructor
        User instructor = new User();
        instructor.setName("Dr. Ada");
        instructor.setEmail("ada@uni.de");
        instructor.setRole(Role.INSTRUCTOR);
        em.persist(instructor);

        // Zwei Kurse vom Instructor
        Course c1 = new Course();
        c1.setTitle("Databases");
        c1.setInstructor(instructor);
        em.persist(c1);

        Course c2 = new Course();
        c2.setTitle("GraphQL");
        c2.setInstructor(instructor);
        em.persist(c2);

        // Students
        User sA = new User();
        sA.setName("Student A");
        sA.setEmail("a@uni.de");
        sA.setRole(Role.STUDENT);
        em.persist(sA);

        User sB = new User();
        sB.setName("Student B");
        sB.setEmail("b@uni.de");
        sB.setRole(Role.STUDENT);
        em.persist(sB);

        // Enrollments:
        // c1: 2 enrollments (1 ACTIVE, 1 COMPLETED)
        Enrollment e1 = new Enrollment();
        e1.setCourse(c1);
        e1.setStudent(sA);
        e1.setStatus(EnrollmentStatus.ACTIVE);
        e1.setEnrolledAt(OffsetDateTime.now().minusDays(2));

        em.persist(e1);

        Enrollment e2 = new Enrollment();
        e2.setCourse(c1);
        e2.setStudent(sB);
        e2.setStatus(EnrollmentStatus.COMPLETED);
        e2.setEnrolledAt(OffsetDateTime.parse("2026-01-01T10:00:00+01:00"));
        em.persist(e2);

        // c2: 1 enrollment (ACTIVE)
        Enrollment e3 = new Enrollment();
        e3.setCourse(c2);
        e3.setStudent(sA);
        e3.setStatus(EnrollmentStatus.ACTIVE);
        e3.setEnrolledAt(OffsetDateTime.parse("2026-01-04T10:00:00+01:00"));
        em.persist(e3);

        // Damit countAssignmentsByCourseIds / countSubmissionsByCourseIds funktionieren,
        // brauchst du i.d.R. Lessons + Assignments (weil Assignment meist an Lesson hängt).
        // c1: 1 lesson, 2 assignments
        Lesson c1l1 = new Lesson();
        c1l1.setCourse(c1);
        c1l1.setTitle("C1-L1");
        c1l1.setPosition(1);
        em.persist(c1l1);

        Assignment c1a1 = new Assignment();
        c1a1.setLesson(c1l1);
        c1a1.setTitle("c1a1");
        c1a1.setDueDate(OffsetDateTime.parse("2026-02-04T10:00:00+01:00"));
        c1a1.setMaxPoints(100);
        em.persist(c1a1);

        Assignment c1a2 = new Assignment();
        c1a2.setLesson(c1l1);
        c1a2.setTitle("c1a2");
        c1a2.setDueDate(OffsetDateTime.parse("2026-02-04T10:00:00+01:00"));
        c1a2.setMaxPoints(100);
        em.persist(c1a2);

        // c2: 1 lesson, 1 assignment
        Lesson c2l1 = new Lesson();
        c2l1.setCourse(c2);
        c2l1.setTitle("C2-L1");
        c2l1.setPosition(1);
        em.persist(c2l1);

        Assignment c2a1 = new Assignment();
        c2a1.setLesson(c2l1);
        c2a1.setTitle("c2a1");
        c2a1.setDueDate(OffsetDateTime.parse("2026-02-07T10:00:00+01:00"));
        c2a1.setMaxPoints(100);
        em.persist(c2a1);

        // Submissions:
        // c1: 1 submission (für Assignment c1a1)
        Submission sub1 = new Submission();
        sub1.setAssignment(c1a1);
        sub1.setStudent(sA);
        sub1.setSubmittedAt(t1);
        em.persist(sub1);

        // c2: 2 submissions (für Assignment c2a1 von zwei Students)
        Submission sub2 = new Submission();
        sub2.setAssignment(c2a1);
        sub2.setStudent(sA);
        sub2.setSubmittedAt(t1);
        em.persist(sub2);

        Submission sub3 = new Submission();
        sub3.setAssignment(c2a1);
        sub3.setStudent(sB);
        sub3.setSubmittedAt(t2);
        em.persist(sub3);

        flushAndClear();

        long instructorId = instructor.getId();

        // ---------- Act ----------
        CourseSummaryResponse res = service.getSummary(instructorId);

        // ---------- Assert ----------
        assertThat(res).isNotNull();
        assertThat(res.instructorId()).isEqualTo(instructorId);
        assertThat(res.courses()).hasSize(2);

        // Reihenfolge ist nicht garantiert -> per ID suchen
        var dto1 = res.courses().stream().filter(d -> d.id() == c1.getId()).findFirst().orElseThrow();
        var dto2 = res.courses().stream().filter(d -> d.id() == c2.getId()).findFirst().orElseThrow();

        // c1 expectations:
        // enrollments: 2
        // active: 1, completed: 1
        // assignments: 2
        // submissions: 1
        assertThat(dto1.title()).isEqualTo("Databases");
        assertThat(dto1.enrollmentCount()).isEqualTo(2);
        assertThat(dto1.activeCount()).isEqualTo(1);
        assertThat(dto1.completedCount()).isEqualTo(1);
        assertThat(dto1.assignmentCount()).isEqualTo(2);
        assertThat(dto1.submissionCount()).isEqualTo(1);

        // c2 expectations:
        // enrollments: 1
        // active: 1, completed: 0
        // assignments: 1
        // submissions: 2
        assertThat(dto2.title()).isEqualTo("GraphQL");
        assertThat(dto2.enrollmentCount()).isEqualTo(1);
        assertThat(dto2.activeCount()).isEqualTo(1);
        assertThat(dto2.completedCount()).isEqualTo(0);
        assertThat(dto2.assignmentCount()).isEqualTo(1);
        assertThat(dto2.submissionCount()).isEqualTo(2);
    }
}