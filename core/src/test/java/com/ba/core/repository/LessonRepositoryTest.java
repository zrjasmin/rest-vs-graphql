//package com.ba.core.repository;
//
//import com.ba.core.config.JpaTestConfig;
//import com.ba.core.model.*;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
//import org.springframework.data.domain.Sort;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@Testcontainers
//@DataJpaTest
//@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
//@ContextConfiguration(classes = JpaTestConfig.class)
//class LessonRepositoryTest {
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
//
//
//    @Autowired
//    LessonRepository lessonRepository;
//
//    @Test
//    void contextLoads() {
//        assertThat(lessonRepository).isNotNull();
//    }
//
//    @Autowired org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager em;
//
//
//
//    @Test
//    void findByCourseId_sortsByPositionAsc() {
//        // Arrange
//        User instructor = persistInstructor("Instructor A");
//        Course course = persistCourse("Course 1", instructor);
//
//        persistLesson(course, "L2", 2);
//        persistLesson(course, "L1", 1);
//        persistLesson(course, "L3", 3);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Lesson> result = lessonRepository.findByCourse_Id(
//                course.getId(),
//                Sort.by(Sort.Direction.ASC, "position")
//        );
//
//        // Assert
//        assertThat(result).hasSize(3);
//        assertThat(result)
//                .extracting(Lesson::getTitle)
//                .containsExactly("L1", "L2", "L3");
//        assertThat(result)
//                .extracting(Lesson::getPosition)
//                .containsExactly(1, 2, 3);
//    }
//
//    @Test
//    void findByCourseId_returnsOnlyLessonsOfThatCourse() {
//        // Arrange
//        User instructor = persistInstructor("Instructor A");
//        Course c1 = persistCourse("Course 1", instructor);
//        Course c2 = persistCourse("Course 2", instructor);
//
//        persistLesson(c1, "C1-L1", 1);
//        persistLesson(c1, "C1-L2", 2);
//        persistLesson(c2, "C2-L1", 1);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Lesson> result = lessonRepository.findByCourse_Id(
//                c1.getId(),
//                Sort.by(Sort.Direction.ASC, "position")
//        );
//
//        // Assert
//        assertThat(result)
//                .extracting(Lesson::getTitle)
//                .containsExactly("C1-L1", "C1-L2");
//    }
//
//    @Test
//    void countLessonsByCourseIds_countsCorrectly() {
//        // Arrange
//        User instructor = persistInstructor("Instructor A");
//        Course c1 = persistCourse("Course 1", instructor);
//        Course c2 = persistCourse("Course 2", instructor);
//
//        persistLesson(c1, "C1-L1", 1);
//        persistLesson(c1, "C1-L2", 2);
//        persistLesson(c1, "C1-L3", 3);
//
//        persistLesson(c2, "C2-L1", 1);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Object[]> rows = lessonRepository.countLessonsByCourseIds(List.of(c1.getId(), c2.getId()));
//
//        // Assert (Map bauen für einfache Checks)
//        Map<Long, Integer> counts = rows.stream().collect(Collectors.toMap(
//                r -> (Long) r[0],
//                r -> ((Number) r[1]).intValue()
//        ));
//
//        assertThat(counts.get(c1.getId())).isEqualTo(3);
//        assertThat(counts.get(c2.getId())).isEqualTo(1);
//    }
//
//    private User persistInstructor(String name) {
//        User u = new User();
//        u.setName(name);
//        u.setRole(Role.INSTRUCTOR);
//        u.setEmail(name.toLowerCase().replace(" ", ".") + "@test.local");
//        em.persist(u);
//        return u;
//    }
//
//    private Course persistCourse(String title, User instructor) {
//        Course c = new Course();
//        c.setTitle(title);
//        c.setDescription("desc");
//        c.setInstructor(instructor);
//        em.persist(c);
//        return c;
//    }
//
//    private Lesson persistLesson(Course course, String title, int position) {
//        Lesson l = new Lesson();
//        l.setCourse(course);
//        l.setTitle(title);
//        l.setPosition(position);
//        em.persist(l);
//        return l;
//    }
//}
