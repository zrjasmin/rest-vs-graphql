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
//class SubmissionRepositoryTest {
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
//    SubmissionRepository submissionRepository;
//
//    @Test
//    void contextLoads() {
//        assertThat(submissionRepository).isNotNull();
//    }
//
//    @Autowired org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager em;
//
//    // ---------- helpers ----------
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
//    private Lesson persistLesson(Course course, String title, int position) {
//        Lesson l = new Lesson();
//        l.setCourse(course);
//        l.setTitle(title);
//        l.setPosition(position);
//        em.persist(l);
//        return l;
//    }
//
//    private Assignment persistAssignment(Lesson lesson, String title, OffsetDateTime dueDate) {
//        Assignment a = new Assignment();
//        a.setLesson(lesson);
//        a.setTitle(title);
//        a.setDueDate(dueDate);
//        em.persist(a);
//        return a;
//    }
//
//    private Submission persistSubmission(User student, Assignment assignment, Integer points, OffsetDateTime submittedAt) {
//        Submission s = new Submission();
//        s.setStudent(student);
//        s.setAssignment(assignment);
//        s.setPointsAwarded(points);
//        s.setSubmittedAt(submittedAt);
//        em.persist(s);
//        return s;
//    }
//
//    private static Object[] unwrapRow(Object[] row) {
//        if (row != null && row.length == 1 && row[0] instanceof Object[] inner) {
//            return inner;
//        }
//        return row;
//    }
//
//    // ---------- tests ----------
//
//    @Test
//    void findByAssignmentId_returnsSorted() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student1 = persistUser(Role.STUDENT, "Student 1");
//        var student2 = persistUser(Role.STUDENT, "Student 2");
//
//
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var assignment = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//
//        var t1 = OffsetDateTime.now().minusHours(2);
//        var t2 = OffsetDateTime.now().minusHours(1);
//
//        persistSubmission(student1, assignment, null, t2);
//        persistSubmission(student2, assignment, null, t1);
//
//        em.flush();
//        em.clear();
//
//        // Act (asc by submittedAt)
//        List<Submission> res = submissionRepository.findByAssignment_Id(
//                assignment.getId(),
//                Sort.by(Sort.Direction.ASC, "submittedAt")
//        );
//
//        // Assert
//        assertThat(res).hasSize(2);
//        assertThat(res.get(0).getSubmittedAt()).isBefore(res.get(1).getSubmittedAt());
//    }
//
//    @Test
//    void findByAssignmentIdAndStudentId_findsSubmission() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var assignment = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//
//        persistSubmission(student, assignment, 10, OffsetDateTime.now());
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Optional<Submission> res =
//                submissionRepository.findByAssignment_IdAndStudent_Id(assignment.getId(), student.getId());
//
//        // Assert
//        assertThat(res).isPresent();
//        assertThat(res.get().getPointsAwarded()).isEqualTo(10);
//    }
//
//    @Test
//    void existsByAssignmentIdAndStudentId_returnsTrueIfExists() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var assignment = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//
//        persistSubmission(student, assignment, null, OffsetDateTime.now());
//
//        em.flush();
//        em.clear();
//
//        // Act + Assert
//        assertThat(submissionRepository.existsByAssignment_IdAndStudent_Id(assignment.getId(), student.getId())).isTrue();
//        assertThat(submissionRepository.existsByAssignment_IdAndStudent_Id(assignment.getId(), 999L)).isFalse();
//    }
//
//    @Test
//    void avgPointsByAssignmentId_ignoresNullPoints() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var s1 = persistUser(Role.STUDENT, "S1");
//        var s2 = persistUser(Role.STUDENT, "S2");
//
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var assignment = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//
//        persistSubmission(s1, assignment, 10, OffsetDateTime.now().minusHours(1));
//        persistSubmission(s2, assignment, null, OffsetDateTime.now().minusHours(2)); // ignored
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Double avg = submissionRepository.avgPointsByAssignmentId(assignment.getId());
//
//        // Assert
//        assertThat(avg).isEqualTo(10.0);
//    }
//
//    @Test
//    void countSubmittedByUserAndCourse_countsAcrossAllAssignmentsInCourse() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var a1 = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//        var a2 = persistAssignment(lesson, "A2", OffsetDateTime.now().plusDays(2));
//
//        persistSubmission(student, a1, null, OffsetDateTime.now().minusHours(1));
//        persistSubmission(student, a2, null, OffsetDateTime.now().minusHours(2));
//
//        em.flush();
//        em.clear();
//
//        // Act
//        long cnt = submissionRepository.countSubmittedByUserAndCourse(student.getId(), course.getId());
//
//        // Assert
//        assertThat(cnt).isEqualTo(2L);
//    }
//
//    @Test
//    void findByAssignmentIdWithStudent_fetchesStudentAndSortsDesc() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var s1 = persistUser(Role.STUDENT, "S1");
//        var s2 = persistUser(Role.STUDENT, "S2");
//
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var assignment = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//
//        var older = OffsetDateTime.now().minusDays(1);
//        var newer = OffsetDateTime.now().minusHours(1);
//
//        persistSubmission(s1, assignment, null, older);
//        persistSubmission(s2, assignment, null, newer);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Submission> res = submissionRepository.findByAssignmentIdWithStudent(assignment.getId());
//
//        // Assert: desc by submittedAt
//        assertThat(res).hasSize(2);
//        assertThat(res.get(0).getSubmittedAt()).isAfter(res.get(1).getSubmittedAt());
//
//        // Assert: student fetched (join fetch)
//        assertThat(res.get(0).getStudent().getEmail()).isNotBlank();
//    }
//
//    @Test
//    void countSubmissionsByCourseIds_countsCorrectly() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var student = persistUser(Role.STUDENT, "Student");
//
//        var c1 = persistCourse(instructor, "C1");
//        var c2 = persistCourse(instructor, "C2");
//
//        var l1 = persistLesson(c1, "L1", 1);
//        var l2 = persistLesson(c2, "L2", 1);
//
//        var a1 = persistAssignment(l1, "A1", OffsetDateTime.now().plusDays(1));
//        var a2 = persistAssignment(l1, "A2", OffsetDateTime.now().plusDays(2));
//        var b1 = persistAssignment(l2, "B1", OffsetDateTime.now().plusDays(1));
//
//        persistSubmission(student, a1, null, OffsetDateTime.now().minusHours(1));
//        persistSubmission(student, a2, null, OffsetDateTime.now().minusHours(2));
//        persistSubmission(student, b1, null, OffsetDateTime.now().minusHours(3));
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Object[]> rows = submissionRepository.countSubmissionsByCourseIds(List.of(c1.getId(), c2.getId()));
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
//}