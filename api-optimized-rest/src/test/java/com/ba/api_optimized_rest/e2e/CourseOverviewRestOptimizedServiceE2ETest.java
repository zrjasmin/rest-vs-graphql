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
@Transactional
class CourseOverviewRestOptimizedServiceE2ETest {

    private static final String URL_TEMPLATE = "/api/students/{studentId}/courses/{courseId}/details";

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

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @Test
    @Transactional
    void getCourseOverview_e2e_returnsOverview_andProgress_andLessonAssignmentCounts() throws Exception {
        // ---------- Arrange ----------
        var base = OffsetDateTime.parse("2026-03-02T10:00:00+01:00");
        // Users
        User instructor = new User();
        instructor.setName("Dr. Ada");
        instructor.setEmail("ada@uni.de");
        instructor.setRole(Role.INSTRUCTOR);
        em.persist(instructor);

        User student = new User();
        student.setName("Max");
        student.setEmail("max@uni.de");
        student.setRole(Role.STUDENT);
        em.persist(student);

        // Course
        Course course = new Course();
        course.setTitle("GraphQL 101");
        course.setDescription("Intro course");
        course.setInstructor(instructor);
        em.persist(course);

        // Lessons (ordered by position)
        Lesson l1 = new Lesson();
        l1.setCourse(course);
        l1.setTitle("Lesson 1");
        l1.setPosition(1);
        em.persist(l1);

        Lesson l2 = new Lesson();
        l2.setCourse(course);
        l2.setTitle("Lesson 2");
        l2.setPosition(2);
        em.persist(l2);

        // Assignments: l1 has 2, l2 has 1 => totalAssignments(course)=3
        Assignment a1 = new Assignment();
        a1.setLesson(l1);
        a1.setTitle("a1");
        a1.setMaxPoints(100);
        a1.setDueDate(base.plusDays(1));
        em.persist(a1);

        Assignment a2 = new Assignment();
        a2.setLesson(l1);
        a2.setTitle("a2");
        a2.setMaxPoints(100);
        a2.setDueDate(base.plusDays(3));
        em.persist(a2);

        Assignment a3 = new Assignment();
        a3.setLesson(l2);
        a3.setTitle("a3");
        a3.setMaxPoints(100);
        a3.setDueDate(base.plusDays(5));
        em.persist(a3);

        // Enrollment (status should appear)
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(base.minusDays(5));
        em.persist(enrollment);

        // Submissions: student submitted 2 out of 3 => progress = floor(2*100/3)=66
        Submission s1 = new Submission();
        s1.setAssignment(a1);
        s1.setStudent(student);
        s1.setSubmittedAt(base.plusDays(2));
        em.persist(s1);

        Submission s2 = new Submission();
        s2.setAssignment(a2);
        s2.setStudent(student);
        s2.setSubmittedAt(base.plusDays(1));
        em.persist(s2);

        flushAndClear();

        long studentId = student.getId();
        long courseId = course.getId();
        long instructorId = instructor.getId();

        // ---------- Act + Assert ----------
        mockMvc.perform(get(URL_TEMPLATE, studentId, courseId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))

                // root fields (DTO: id)
                .andExpect(jsonPath("$.id").value((int) courseId))
                .andExpect(jsonPath("$.title").value("GraphQL 101"))
                .andExpect(jsonPath("$.description").value("Intro course"))

                // instructor dto
                .andExpect(jsonPath("$.instructor.id").value((int) instructorId))
                .andExpect(jsonPath("$.instructor.name").value("Dr. Ada"))
                .andExpect(jsonPath("$.instructor.email").value("ada@uni.de"))

                // enrollmentStatus (DTO fieldname)
                .andExpect(jsonPath("$.enrollmentStatus").value("ACTIVE"))

                // progress dto (DTO: progress.progress)
                .andExpect(jsonPath("$.progress.submitted").value(2))
                .andExpect(jsonPath("$.progress.total").value(3))
                .andExpect(jsonPath("$.progress.progress").value(66))

                // lessons + assignmentsCount (DTO: assignmentsCount)
                .andExpect(jsonPath("$.lessons", hasSize(2)))
                .andExpect(jsonPath("$.lessons[0].position").value(1))
                .andExpect(jsonPath("$.lessons[0].title").value("Lesson 1"))
                .andExpect(jsonPath("$.lessons[0].assignmentsCount").value(2))
                .andExpect(jsonPath("$.lessons[1].position").value(2))
                .andExpect(jsonPath("$.lessons[1].title").value("Lesson 2"))
                .andExpect(jsonPath("$.lessons[1].assignmentsCount").value(1))

                // ids check (optional)
                .andExpect(jsonPath("$.lessons[*].id",
                        containsInAnyOrder(
                                l1.getId().intValue(),
                                l2.getId().intValue()
                        )))

                // nextAssignment
                .andExpect(jsonPath("$.nextAssignment").isNotEmpty())
                .andExpect(jsonPath("$.nextAssignment.id").value(a1.getId().intValue()))
                .andExpect(jsonPath("$.nextAssignment.title").value("a1"))

    // ✅ dueDate ist jetzt String (ISO-LocalDate)
                    .andExpect(jsonPath("$.nextAssignment.dueDate").value(
                            a1.getDueDate().toLocalDate().toString()
                    ))

    // ✅ daysLeft ist jetzt Integer (hier: base +1 vs base => 1)
                    .andExpect(jsonPath("$.nextAssignment.daysLeft").value(1));
        }

    @Test
    @Transactional
    void getCourseOverview_e2e_statusIsNONE_whenNoEnrollment() throws Exception {
        // ---------- Arrange ----------
        User instructor = new User();
        instructor.setName("Dr. Ada");
        instructor.setEmail("ada@uni.de");
        instructor.setRole(Role.INSTRUCTOR);
        em.persist(instructor);

        User student = new User();
        student.setName("Max");
        student.setEmail("max@uni.de");
        student.setRole(Role.STUDENT);
        em.persist(student);

        Course course = new Course();
        course.setTitle("REST 101");
        course.setDescription("Intro REST");
        course.setInstructor(instructor);
        em.persist(course);

        flushAndClear();

        long studentId = student.getId();
        long courseId = course.getId();

        // ---------- Act + Assert ----------
        mockMvc.perform(get(URL_TEMPLATE, studentId, courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrollmentStatus").value("NONE"))
                .andExpect(jsonPath("$.progress.submitted").value(0))
                .andExpect(jsonPath("$.progress.total").value(0))
                .andExpect(jsonPath("$.progress.progress").value(0))
                .andExpect(jsonPath("$.nextAssignment").isEmpty());
    }
}