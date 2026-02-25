package com.ba.api_standard.rest.e2e;

import com.ba.api_standard.ApiStandardApplication;
import com.ba.api_standard.config.AppTestOverrides;
import com.ba.api_standard.persistence.jpa.*;
import com.ba.core.model.*;
import com.ba.core.repository.jpa.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Clock;
import java.time.OffsetDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@Testcontainers
@SpringBootTest(classes = ApiStandardApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("rest")
@Import(AppTestOverrides.class)
class InstructorCourseSummaryRestE2EIT {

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

        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @Autowired MockMvc mockMvc;
    @Autowired Clock clock;

    @Autowired
    UserRepository userRepo;
    @Autowired
    CourseRepository courseRepo;
    @Autowired
    EnrollmentRepository enrollmentRepo;
    @Autowired
    LessonRepository lessonRepo;
    @Autowired
    AssignmentRepository assignmentRepo;
    @Autowired
    SubmissionRepository submissionRepo;

    @Test
    void instructorCourseSummary_rest_endToEnd_returnsAggregatedCounts() throws Exception {
        // -------- Arrange: seed DB --------
        User instructor = new User();
        instructor.setName("instructor");
        instructor.setEmail("instructor@mail.com");
        instructor.setRole(Role.INSTRUCTOR);
        instructor = userRepo.save(instructor);

        User s1 = new User();
        s1.setName("s1");
        s1.setEmail("s1@mail.com");
        s1.setRole(Role.STUDENT);
        s1 = userRepo.save(s1);

        User s2 = new User();
        s2.setName("s2");
        s2.setEmail("s2@mail.com");
        s2.setRole(Role.STUDENT);
        s2 = userRepo.save(s2);

        Course c1 = new Course();
        c1.setInstructor(instructor);
        c1.setTitle("C1");
        c1 = courseRepo.save(c1);

        Course c2 = new Course();
        c2.setInstructor(instructor);
        c2.setTitle("C2");
        c2 = courseRepo.save(c2);

        // Enrollments:
        // c1: s1 ACTIVE, s2 COMPLETED => enrollments=2, active=1, completed=1
        // c2: s1 ACTIVE              => enrollments=1, active=1, completed=0
        enrollmentRepo.save(enrollment(s1, c1, EnrollmentStatus.ACTIVE));
        enrollmentRepo.save(enrollment(s2, c1, EnrollmentStatus.COMPLETED));
        enrollmentRepo.save(enrollment(s1, c2, EnrollmentStatus.ACTIVE));

        // Lessons
        Lesson c1l1 = lessonRepo.save(lesson(c1, "C1-L1", 1));
        Lesson c1l2 = lessonRepo.save(lesson(c1, "C1-L2", 2));
        Lesson c2l1 = lessonRepo.save(lesson(c2, "C2-L1", 1));

        // Assignments:
        // c1: 3, c2: 1
        Assignment a1 = assignmentRepo.save(assignment("a1", c1l1, OffsetDateTime.now(clock).plusDays(1), 100));
        Assignment a2 = assignmentRepo.save(assignment("a2",c1l1, OffsetDateTime.now(clock).plusDays(2), 50));
        Assignment a3 = assignmentRepo.save(assignment("a3",c1l2, OffsetDateTime.now(clock).plusDays(3),100));
        Assignment a4 = assignmentRepo.save(assignment("a4",c2l1, OffsetDateTime.now(clock).plusDays(1),70));

        // Submissions:
        // c1: 4, c2: 1
        submissionRepo.save(submission(s1, a1));
        submissionRepo.save(submission(s2, a1));
        submissionRepo.save(submission(s1, a2));
        submissionRepo.save(submission(s1, a3));
        submissionRepo.save(submission(s1, a4));

        long instructorId = instructor.getId();
        long c1Id = c1.getId();
        long c2Id = c2.getId();


        String url = "/api/instructors/" + instructorId + "/courses/summary";

        // -------- Assert: JSON shape + values --------
        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))

                // Root fields (achte auf deinen DTO-Tippfehler: instrcutorId)
                .andExpect(jsonPath("$.instrcutorId").value((int) instructorId))
                .andExpect(jsonPath("$.course", hasSize(2)))

                // Course 1 checks
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].courseTitle".formatted(c1Id), contains("C1")))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].enrollmentsCount".formatted(c1Id), contains(2)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].activeEnrollmentCount".formatted(c1Id), contains(1)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].completedEnrollmentCount".formatted(c1Id), contains(1)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].assignmentsCount".formatted(c1Id), contains(3)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].submissionCount".formatted(c1Id), contains(4)))

                // Course 2 checks
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].courseTitle".formatted(c2Id), contains("C2")))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].enrollmentsCount".formatted(c2Id), contains(1)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].activeEnrollmentCount".formatted(c2Id), contains(1)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].completedEnrollmentCount".formatted(c2Id), contains(0)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].assignmentsCount".formatted(c2Id), contains(1)))
                .andExpect(jsonPath("$.course[?(@.courseId == %d)].submissionCount".formatted(c2Id), contains(1)));
    }

    // ---------- helpers ----------
    private Enrollment enrollment(User student, Course course, EnrollmentStatus status) {
        Enrollment e = new Enrollment();
        e.setStudent(student);
        e.setCourse(course);
        e.setStatus(status);
        e.setEnrolledAt(OffsetDateTime.now(clock));
        return e;
    }

    private Lesson lesson(Course c, String title, int position) {
        Lesson l = new Lesson();
        l.setCourse(c);
        l.setTitle(title);
        l.setPosition(position);
        return l;
    }

    private Assignment assignment(String title, Lesson lesson, OffsetDateTime due, int maxPoints) {
        Assignment a = new Assignment();
        a.setTitle(title);
        a.setLesson(lesson);
        a.setDueDate(due);
        a.setMaxPoints(maxPoints);
        return a;
    }

    private Submission submission(User student, Assignment assignment) {
        Submission s = new Submission();
        s.setStudent(student);
        s.setAssignment(assignment);
        s.setSubmittedAt(OffsetDateTime.now(clock));
        return s;
    }
}
