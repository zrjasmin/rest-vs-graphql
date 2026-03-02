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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(classes = ApiStandardApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("rest")
@Import(AppTestOverrides.class)
class CourseOverviewRestE2EIT {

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

    @Test
    void courseOverview_rest_endToEnd_returnsMappedDto() throws Exception {
        OffsetDateTime base = OffsetDateTime.now(clock);


        // -------- Arrange: seed DB --------
        User instructor = new User();
        instructor.setName("Instructor");
        instructor.setEmail("inst@mail.com");
        instructor.setRole(Role.INSTRUCTOR);
        instructor = userRepo.save(instructor);

        User student = new User();
        student.setName("Student");
        student.setEmail("student@mail.com");
        student.setRole(Role.STUDENT);
        student = userRepo.save(student);

        Course course = new Course();
        course.setInstructor(instructor);
        course.setTitle("Course 1");
        course.setDescription("Desc");
        course = courseRepo.save(course);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(OffsetDateTime.now(clock));
        enrollmentRepo.save(enrollment);

        Lesson l1 = new Lesson();
        l1.setCourse(course);
        l1.setTitle("L1");
        l1.setPosition(1);
        l1 = lessonRepo.save(l1);

        Lesson l2 = new Lesson();
        l2.setCourse(course);
        l2.setTitle("L2");
        l2.setPosition(2);
        l2 = lessonRepo.save(l2);

        // Assignments: l1 -> 2, l2 -> 0
        Assignment a1 = new Assignment();
        a1.setTitle("a1");
        a1.setMaxPoints(70);
        a1.setLesson(l1);
        a1.setDueDate(base.plusDays(20));
        assignmentRepo.saveAndFlush(a1);

        Assignment a2 = new Assignment();
        a2.setTitle("a2");
        a2.setMaxPoints(80);
        a2.setLesson(l1);
        a2.setDueDate(base.plusDays(30));
        assignmentRepo.saveAndFlush(a2);

        long userId = student.getId();
        long courseId = course.getId();


        System.out.println("BASE=" + base);
        System.out.println("a1Due=" + base.plusDays(20));
        System.out.println("a2Due=" + base.plusDays(30));

        assignmentRepo.flush();
        lessonRepo.flush();
        enrollmentRepo.flush();
        courseRepo.flush();
        userRepo.flush();

        String url = "/api/students/" + userId + "/courses/" + courseId + "/details";

        // -------- Assert: JSON shape + values (Mapper) --------
        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))

                // course info
                .andExpect(jsonPath("$.courseInfoDto").exists())
                .andExpect(jsonPath("$.courseInfoDto.id").value((int) courseId))
                .andExpect(jsonPath("$.courseInfoDto.title").value("Course 1"))
                .andExpect(jsonPath("$.courseInfoDto.description").value("Desc"))

                // instructor nested
                .andExpect(jsonPath("$.courseInfoDto.instructor.name").value("Instructor"))
                .andExpect(jsonPath("$.courseInfoDto.instructor.email").value("inst@mail.com"))

                // enrollmentStatus is string
                .andExpect(jsonPath("$.enrollmentStatus").value("ACTIVE"))

                // progress exists (exakte Werte hängen von deiner UseCase-Logik ab)
                .andExpect(jsonPath("$.progress").exists())
                .andExpect(jsonPath("$.progress.submitted").isNumber())
                .andExpect(jsonPath("$.progress.total").isNumber())
                .andExpect(jsonPath("$.progress.progress").isNumber())

                // lessons mapped + assignment counts per lesson
                .andExpect(jsonPath("$.lessons", hasSize(2)))
                .andExpect(jsonPath("$.lessons[?(@.lessonId == %d)].title".formatted(l1.getId()), contains("L1")))
                .andExpect(jsonPath("$.lessons[?(@.lessonId == %d)].position".formatted(l1.getId()), contains(1)))
                .andExpect(jsonPath("$.lessons[?(@.lessonId == %d)].assignmentCount".formatted(l1.getId()), contains(2)))

                .andExpect(jsonPath("$.lessons[?(@.lessonId == %d)].title".formatted(l2.getId()), contains("L2")))
                .andExpect(jsonPath("$.lessons[?(@.lessonId == %d)].position".formatted(l2.getId()), contains(2)))
                .andExpect(jsonPath("$.lessons[?(@.lessonId == %d)].assignmentCount".formatted(l2.getId()), contains(0)))

                .andExpect(jsonPath("$.nextAssignment").exists())
                .andExpect(jsonPath("$.nextAssignment.title").value("a1"))
                .andExpect(jsonPath("$.nextAssignment.dueDate").isNotEmpty())
                .andExpect(jsonPath("$.nextAssignment.daysLeft").isNumber())
                .andExpect(jsonPath("$.nextAssignment.daysLeft").value(greaterThanOrEqualTo(0)));
    }
}
