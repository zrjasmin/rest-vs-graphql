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
//import java.time.OffsetDateTime;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.stream.Collectors;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//
//@Testcontainers
//@DataJpaTest
//@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
//@ContextConfiguration(classes = JpaTestConfig.class)
//class EnrollmentRepositoryTest {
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
//    @Autowired
//    EnrollmentRepository enrollmentRepository;
//
//    @Test
//    void contextLoads() {
//        assertThat(enrollmentRepository).isNotNull();
//    }
//
//    @Autowired org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager em;
//
//    // -------- helpers --------
//    private User persistUser(Role role, String name) {
//        User u = new User();
//        u.setRole(role);
//        u.setName(name);
//        u.setEmail(name.toLowerCase().replace(" ", ".") + "@test.local");
//        em.persist(u);
//        return u;
//    }
//
//    private Course persistCourse(User instructor, String title) {
//        Course c = new Course();
//        c.setInstructor(instructor);
//        c.setTitle(title);
//        c.setDescription("desc");
//        em.persist(c);
//        return c;
//    }
//
//    private Enrollment persistEnrollment(User student, Course course, EnrollmentStatus status) {
//        Enrollment e = new Enrollment();
//        e.setStudent(student);
//        e.setCourse(course);
//        e.setEnrolledAt(OffsetDateTime.now());
//        e.setStatus(status);
//        em.persist(e);
//        return e;
//    }
//
//    private static Object[] unwrapRow(Object[] row) {
//        if (row != null && row.length == 1 && row[0] instanceof Object[] inner) {
//            return inner;
//        }
//        return row;
//    }
//
//    // -------- tests --------
//
//    @Test
//    void findByStudentId_returnsSorted() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//
//        var c1 = persistCourse(instructor, "C1");
//        var c2 = persistCourse(instructor, "C2");
//
//        // zwei enrollments
//        var e1 = persistEnrollment(student, c1, EnrollmentStatus.ACTIVE);
//        var e2 = persistEnrollment(student, c2, EnrollmentStatus.COMPLETED);
//
//        em.flush();
//        em.clear();
//
//        // Act: nach course.id sortieren, weil Enrollment selbst evtl. keine Sort-Property hat
//        List<Enrollment> res = enrollmentRepository.findByStudentId(
//                student.getId()
//        );
//
//        // Assert
//        assertThat(res).hasSize(2);
//        assertThat(res.get(0).getCourse().getTitle()).isEqualTo("C1");
//        assertThat(res.get(1).getCourse().getTitle()).isEqualTo("C2");
//    }
//
//    @Test
//    void findByCourseId_returnsSorted() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//
//        var s1 = persistUser(Role.STUDENT, "S1");
//        var s2 = persistUser(Role.STUDENT, "S2");
//
//        persistEnrollment(s2, course, EnrollmentStatus.ACTIVE);
//        persistEnrollment(s1, course, EnrollmentStatus.ACTIVE);
//
//        em.flush();
//        em.clear();
//
//        // Act: nach student.id sortieren
//        List<Enrollment> res = enrollmentRepository.findByCourseId(
//                course.getId()
//        );
//
//        // Assert
//        assertThat(res).hasSize(2);
//        assertThat(res.get(0).getStudent().getName()).isEqualTo("S1");
//        assertThat(res.get(1).getStudent().getName()).isEqualTo("S2");
//    }
//
//    @Test
//    void findByStudentIdAndCourseId_findsEnrollment() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//        var course = persistCourse(instructor, "C1");
//
//        var enrollment = persistEnrollment(student, course, EnrollmentStatus.ACTIVE);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Optional<Enrollment> res = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), course.getId());
//
//        // Assert
//        assertThat(res).isPresent();
//        assertThat(res.get().getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
//    }
//
//    @Test
//    void existsByStudentIdAndCourseId_returnsTrueIfExists() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//        var course = persistCourse(instructor, "C1");
//        persistEnrollment(student, course, EnrollmentStatus.ACTIVE);
//
//        em.flush();
//        em.clear();
//
//        // Act + Assert
//        assertThat(enrollmentRepository.existsByStudent_IdAndCourse_Id(student.getId(), course.getId())).isTrue();
//        assertThat(enrollmentRepository.existsByStudent_IdAndCourse_Id(student.getId(), 999L)).isFalse();
//    }
//
//    @Test
//    void findStatusByUserAndCourse_returnsStatusOrEmpty() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//        var course = persistCourse(instructor, "C1");
//
//        persistEnrollment(student, course, EnrollmentStatus.COMPLETED);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Optional<EnrollmentStatus> status =
//                enrollmentRepository.findStatusByUserAndCourse(student.getId(), course.getId());
//
//        Optional<EnrollmentStatus> missing =
//                enrollmentRepository.findStatusByUserAndCourse(student.getId(), 999L);
//
//        // Assert
//        assertThat(status).contains(EnrollmentStatus.COMPLETED);
//        assertThat(missing).isEmpty();
//    }
//
//    @Test
//    void findActiveEnrollmentsWithCourse_fetchesCourseAndFiltersByStatus() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//
//        var c1 = persistCourse(instructor, "C1");
//        var c2 = persistCourse(instructor, "C2");
//
//        persistEnrollment(student, c1, EnrollmentStatus.ACTIVE);
//        persistEnrollment(student, c2, EnrollmentStatus.COMPLETED);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Enrollment> res =
//                enrollmentRepository.findActiveEnrollmentsWithCourse(student.getId(), EnrollmentStatus.ACTIVE);
//
//        // Assert: nur ACTIVE
//        assertThat(res).hasSize(1);
//        Enrollment e = res.get(0);
//        assertThat(e.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
//
//        // wichtiger Teil: Course ist geladen (kein Lazy-Problem)
//        assertThat(e.getCourse().getTitle()).isEqualTo("C1");
//    }
//
//    @Test
//    void countEnrollmentsByCourseIds_countsCorrectly() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var c1 = persistCourse(instructor, "C1");
//        var c2 = persistCourse(instructor, "C2");
//
//        var s1 = persistUser(Role.STUDENT, "S1");
//        var s2 = persistUser(Role.STUDENT, "S2");
//        var s3 = persistUser(Role.STUDENT, "S3");
//
//        // c1: 2 enrollments, c2: 1 enrollment
//        persistEnrollment(s1, c1, EnrollmentStatus.ACTIVE);
//        persistEnrollment(s2, c1, EnrollmentStatus.COMPLETED);
//        persistEnrollment(s3, c2, EnrollmentStatus.ACTIVE);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Object[]> rows = enrollmentRepository.countEnrollmentsByCourseIds(List.of(c1.getId(), c2.getId()));
//
//        // Assert
//        Map<Long, Integer> counts = rows.stream().collect(Collectors.toMap(
//                r -> {
//                    Object[] row = unwrapRow(r);
//                    return ((Number) row[0]).longValue();
//                },
//                r -> {
//                    Object[] row = unwrapRow(r);
//                    return ((Number) row[1]).intValue();
//                }
//        ));
//
//        assertThat(counts.get(c1.getId())).isEqualTo(2);
//        assertThat(counts.get(c2.getId())).isEqualTo(1);
//    }
//
//    @Test
//    void countActiveCompletedByCourseIds_countsPerStatusCorrectly() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var c1 = persistCourse(instructor, "C1");
//        var c2 = persistCourse(instructor, "C2");
//
//        var s1 = persistUser(Role.STUDENT, "S1");
//        var s2 = persistUser(Role.STUDENT, "S2");
//        var s3 = persistUser(Role.STUDENT, "S3");
//        var s4 = persistUser(Role.STUDENT, "S4");
//
//        // c1: ACTIVE=2, COMPLETED=1
//        persistEnrollment(s1, c1, EnrollmentStatus.ACTIVE);
//        persistEnrollment(s2, c1, EnrollmentStatus.ACTIVE);
//        persistEnrollment(s3, c1, EnrollmentStatus.COMPLETED);
//
//        // c2: ACTIVE=0, COMPLETED=1
//        persistEnrollment(s4, c2, EnrollmentStatus.COMPLETED);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Object[]> rows = enrollmentRepository.countActiveCompletedByCourseIds(List.of(c1.getId(), c2.getId()));
//
//        // Assert
//        Map<Long, int[]> counts = rows.stream().collect(Collectors.toMap(
//                r -> {
//                    Object[] row = unwrapRow(r);
//                    return ((Number) row[0]).longValue();
//                },
//                r -> {
//                    Object[] row = unwrapRow(r);
//                    int active = ((Number) row[1]).intValue();
//                    int completed = ((Number) row[2]).intValue();
//                    return new int[]{active, completed};
//                }
//        ));
//
//        assertThat(counts.get(c1.getId())[0]).isEqualTo(2); // active
//        assertThat(counts.get(c1.getId())[1]).isEqualTo(1); // completed
//
//        assertThat(counts.get(c2.getId())[0]).isEqualTo(0); // active
//        assertThat(counts.get(c2.getId())[1]).isEqualTo(1); // completed
//    }
//}