package com.ba.api_optimized_rest.service;

import com.ba.api_optimized_rest.dto.CourseOverviewResponse;
import com.ba.core.model.*;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.LessonRepository;
import com.ba.core.repository.query.AssignmentQueryRepository;
import com.ba.core.repository.query.EnrollmentQueryRepository;
import com.ba.core.repository.query.SubmissionQueryRepository;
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

import jakarta.persistence.EntityManager;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("naive")
@ComponentScan(basePackages = {
        "com.ba.api_optimized_rest.persistence.naive",
        "com.ba.api_optimized_rest.persistence.optimized"
})
@Import(CourseOverviewRestService.class)
class CourseOverviewRestServiceTest {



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

    @Autowired CourseOverviewRestService service;


    @Test
    void getCourseOverview_returnsExpectedOverview_andCalculatesProgress() {
        // ---------- Arrange (persist test data) ----------
        // NOTE: Passe die Konstruktoren/Builder an eure Entities an.
        var now = OffsetDateTime.parse("2026-03-02T10:00:00+01:00");

        User instructor = new User(/* ... */);
        instructor.setName("Dr. Ada");
        instructor.setEmail("ada@uni.de");
        instructor.setRole(Role.INSTRUCTOR);
        em.persist(instructor);

        User student = new User(/* ... */);
        student.setName("Max");
        student.setEmail("max@uni.de");
        student.setRole(Role.STUDENT);
        em.persist(student);

        Course course = new Course(/* ... */);
        course.setTitle("GraphQL 101");
        course.setDescription("Intro course");
        course.setInstructor(instructor);
        em.persist(course);

        Lesson l1 = new Lesson(/* ... */);
        l1.setCourse(course);
        l1.setTitle("Lesson 1");
        l1.setPosition(1);
        em.persist(l1);

        Lesson l2 = new Lesson(/* ... */);
        l2.setCourse(course);
        l2.setTitle("Lesson 2");
        l2.setPosition(2);
        em.persist(l2);

        // 2 Assignments in Lesson 1, 1 Assignment in Lesson 2  => totalAssignments = 3
        Assignment a1 = new Assignment(/* ... */);
        a1.setLesson(l1);
        a1.setMaxPoints(100);
        a1.setDueDate(now.plusDays(7));
        a1.setTitle("a1");
        em.persist(a1);

        Assignment a2 = new Assignment(/* ... */);
        a2.setTitle("a2");
        a2.setLesson(l1);
        a2.setMaxPoints(70);
        a2.setDueDate(now.plusDays(8));

        em.persist(a2);

        Assignment a3 = new Assignment(/* ... */);
        a3.setTitle("a3");
        a3.setLesson(l2);
        a3.setMaxPoints(100);
        a3.setDueDate(now.plusDays(9));

        em.persist(a3);

        // Enrollment: status z.B. ACTIVE
        Enrollment enrollment = new Enrollment(/* ... */);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(now.minusDays(2));
        em.persist(enrollment);

        // Submissions: student submitted 2 of 3 assignments => progress = floor(2*100/3)=66
        Submission s1 = new Submission(/* ... */);
        s1.setAssignment(a1);
        s1.setStudent(student);
        s1.setSubmittedAt(now);
        em.persist(s1);

        Submission s2 = new Submission(/* ... */);
        s2.setAssignment(a2);
        s2.setStudent(student);
        s2.setSubmittedAt(now.plusHours(2));
        em.persist(s2);



        long studentId = student.getId();
        long courseId = course.getId();

        // ---------- Act ----------
        CourseOverviewResponse res = service.getCourseOverview(studentId, courseId);

        // ---------- Assert ----------
        assertThat(res).isNotNull();
        assertThat(res.id()).isEqualTo(courseId);
        assertThat(res.title()).isEqualTo("GraphQL 101");
        assertThat(res.description()).isEqualTo("Intro course");

        assertThat(res.instructor().id()).isEqualTo(instructor.getId());
        assertThat(res.instructor().name()).isEqualTo("Dr. Ada");
        assertThat(res.instructor().email()).isEqualTo("ada@uni.de");

        assertThat(res.enrollmentStatus()).isEqualTo("ACTIVE");

        assertThat(res.progress().submitted()).isEqualTo(2);
        assertThat(res.progress().total()).isEqualTo(3);
        assertThat(res.progress().progress()).isEqualTo(66);

        assertThat(res.lessons()).hasSize(2);

        // Reihenfolge nach position asc
        assertThat(res.lessons().get(0).position()).isEqualTo(1);
        assertThat(res.lessons().get(0).assignmentsCount()).isEqualTo(2);

        assertThat(res.lessons().get(1).position()).isEqualTo(2);
        assertThat(res.lessons().get(1).assignmentsCount()).isEqualTo(1);

        assertThat(res.nextAssignment()).isNotNull();
        assertThat(res.nextAssignment().id()).isEqualTo(a1.getId());
        assertThat(res.nextAssignment().title()).isEqualTo("a1");
        assertThat(res.nextAssignment().dueDate()).isEqualTo(a1.getDueDate());
        assertThat(res.nextAssignment().daysLeft()).isEqualTo(7L);
    }
}