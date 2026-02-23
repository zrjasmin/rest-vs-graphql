package com.ba.api_optimized_rest.e2e;

import com.ba.core.model.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.OffsetDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("optimized")
@ComponentScan(basePackages = {
        "com.ba.api_optimized_rest.persistence.naive",
        "com.ba.api_optimized_rest.persistence.optimized"
})
class CourseSummaryRestOptimizedServiceE2ETest {

    private static final String URL_TEMPLATE = "/api/instructors/{instructorId}/courses/summary";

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

    @Autowired MockMvc mockMvc;
    @Autowired EntityManager em;



    @Test
    @Transactional
    void getSummary_e2e_returnsCountsPerCourse() throws Exception {
        // ---------- Arrange ----------
        OffsetDateTime t1 = OffsetDateTime.parse("2026-02-01T10:00:00+01:00");
        OffsetDateTime t2 = OffsetDateTime.parse("2026-02-01T12:00:00+01:00");

        User instructor = new User();
        instructor.setName("Dr. Ada");
        instructor.setEmail("ada@uni.de");
        instructor.setRole(Role.INSTRUCTOR);
        em.persist(instructor);

        Course c1 = new Course();
        c1.setTitle("Databases");
        c1.setInstructor(instructor);
        em.persist(c1);

        Course c2 = new Course();
        c2.setTitle("GraphQL");
        c2.setInstructor(instructor);
        em.persist(c2);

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
        e1.setEnrolledAt(OffsetDateTime.parse("2026-01-01T10:00:00+01:00"));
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
        e3.setEnrolledAt(OffsetDateTime.parse("2026-01-01T10:00:00+01:00"));
        em.persist(e3);

        // Lessons + Assignments (damit countAssignmentsByCourseIds sauber funktioniert)
        Lesson c1l1 = new Lesson();
        c1l1.setCourse(c1);
        c1l1.setTitle("C1-L1");
        c1l1.setPosition(1);
        em.persist(c1l1);

        Assignment c1a1 = new Assignment();
        c1a1.setTitle("c1a1");
        c1a1.setLesson(c1l1);
        c1a1.setMaxPoints(100);
        c1a1.setDueDate(OffsetDateTime.parse("2026-02-05T10:00:00+01:00"));
        em.persist(c1a1);

        Assignment c1a2 = new Assignment();
        c1a2.setTitle("c1a2");
        c1a2.setLesson(c1l1);
        c1a2.setMaxPoints(100);
        c1a2.setDueDate(OffsetDateTime.parse("2026-02-05T10:00:00+01:00"));
        em.persist(c1a2);

        Lesson c2l1 = new Lesson();
        c2l1.setCourse(c2);
        c2l1.setTitle("C2-L1");
        c2l1.setPosition(1);
        em.persist(c2l1);

        Assignment c2a1 = new Assignment();
        c2a1.setTitle("c2a1");
        c2a1.setLesson(c2l1);
        c2a1.setMaxPoints(100);
        c2a1.setDueDate(OffsetDateTime.parse("2026-02-05T10:00:00+01:00"));
        em.persist(c2a1);

        // Submissions:
        // c1: 1 submission
        Submission sub1 = new Submission();
        sub1.setAssignment(c1a1);
        sub1.setStudent(sA);
        sub1.setSubmittedAt(t1);
        em.persist(sub1);

        // c2: 2 submissions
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


        long instructorId = instructor.getId();
        long c1Id = c1.getId();
        long c2Id = c2.getId();

        // ---------- Act + Assert (HTTP) ----------
        mockMvc.perform(get(URL_TEMPLATE, instructorId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))

                // root
                .andExpect(jsonPath("$.instructorId").value((int) instructorId))
                .andExpect(jsonPath("$.courses", hasSize(2)))
                .andExpect(jsonPath("$.courses[*].id",
                        containsInAnyOrder((int) c1Id, (int) c2Id)))

                // course1 (Databases): enroll=2, active=1, completed=1, assignments=2, submissions=1
                // Jayway JsonPath filter:
                .andExpect(jsonPath("$.courses[?(@.id==" + c1Id + ")].title").value(hasItem("Databases")))
                .andExpect(jsonPath("$.courses[?(@.id==" + c1Id + ")].enrollmentCount").value(hasItem(2)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c1Id + ")].activeCount").value(hasItem(1)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c1Id + ")].completedCount").value(hasItem(1)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c1Id + ")].assignmentCount").value(hasItem(2)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c1Id + ")].submissionCount").value(hasItem(1)))

                // course2 (GraphQL): enroll=1, active=1, completed=0, assignments=1, submissions=2
                .andExpect(jsonPath("$.courses[?(@.id==" + c2Id + ")].title").value(hasItem("GraphQL")))
                .andExpect(jsonPath("$.courses[?(@.id==" + c2Id + ")].enrollmentCount").value(hasItem(1)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c2Id + ")].activeCount").value(hasItem(1)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c2Id + ")].completedCount").value(hasItem(0)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c2Id + ")].assignmentCount").value(hasItem(1)))
                .andExpect(jsonPath("$.courses[?(@.id==" + c2Id + ")].submissionCount").value(hasItem(2)));
    }

    @Test
    void getSummary_e2e_returnsEmptyCourses_whenInstructorHasNoCourses() throws Exception {
        long instructorId = 424242L;

        mockMvc.perform(get(URL_TEMPLATE, instructorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructorId").value((int) instructorId))
                .andExpect(jsonPath("$.courses", hasSize(0)));
    }
}