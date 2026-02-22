//package com.ba.core.repository;
//import com.ba.core.config.JpaTestConfig;
//import com.ba.core.model.Course;
//import com.ba.core.model.Role;
//import com.ba.core.model.User;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import java.util.List;
//import java.util.Optional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@Testcontainers
//@DataJpaTest
//@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
//@ContextConfiguration(classes = JpaTestConfig.class)
//class CourseRepositoryTest {
//    @Container
//    static final PostgreSQLContainer<?> postgres =
//            new PostgreSQLContainer<>("postgres:16")
//                    .withDatabaseName("testdb")
//                    .withUsername("bd")
//                    .withPassword("test");
//
//    @DynamicPropertySource
//    static void registerPgProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
//
//        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
//
//        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
//
//        registry.add("spring.flyway.enabled", () -> "false");
//    }
//    @Autowired
//    CourseRepository courseRepository;
//
//    @Test
//    void contextLoads() {
//        assertThat(courseRepository).isNotNull();
//        // Startet Spring Data JPA Kontext
//        // -> wenn das grün ist, werden Repo + Entities gefunden
//    }
//
//    @Autowired org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager em;
//
//    @Test
//    void findByInstructorId_returnsOnlyCoursesOfThatInstructor() {
//        // Arrange
//        User instructor1 = persistInstructor("Instructor A");
//        User instructor2 = persistInstructor("Instructor B");
//
//        Course c1 = persistCourse("Course 1", instructor1);
//        Course c2 = persistCourse("Course 2", instructor1);
//        persistCourse("Other Course", instructor2);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Course> result =
//                courseRepository.findByInstructorId(instructor1.getId());
//
//        // Assert
//        assertThat(result)
//                .extracting(Course::getTitle)
//                .containsExactlyInAnyOrder("Course 1", "Course 2");
//
//        assertThat(result)
//                .allMatch(c -> c.getInstructor().getId().equals(instructor1.getId()));
//    }
///*
//    @Test
//    void findWithInstructorById_fetchesInstructorEagerly() {
//        // Arrange
//        User instructor = persistInstructor("Instructor A");
//        Course course = persistCourse("Course 1", instructor);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Course loaded =
//                courseRepository.findWithInstructorById(course.getId())
//                        .orElseThrow();
//
//        // Assert
//        assertThat(loaded.getTitle()).isEqualTo("Course 1");
//
//        // wichtig: kein LazyInitializationException
//        assertThat(loaded.getInstructor().getName())
//                .isEqualTo("Instructor A");
//    }
//
//    @Test
//    void findWithInstructorById_returnsEmptyIfNotFound() {
//        // Act
//        Optional<Course> result =
//                courseRepository.findWithInstructorById(999L);
//
//        // Assert
//        assertThat(result).isEmpty();
//    }
//*/
//    private User persistInstructor(String name) {
//        User u = new User();
//        u.setName(name);
//        u.setEmail("mail");
//        u.setRole(Role.INSTRUCTOR);
//        em.persist(u);
//        return u;
//    }
//
//    private Course persistCourse(String title, User instructor) {
//        Course c = new Course();
//        c.setTitle(title);
//        c.setInstructor(instructor);
//        em.persist(c);
//        return c;
//    }
//}
