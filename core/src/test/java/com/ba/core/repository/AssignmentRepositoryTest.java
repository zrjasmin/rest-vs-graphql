//package com.ba.core.repository;
//
//import com.ba.core.config.JpaTestConfig;
//import com.ba.core.model.*;
//import com.ba.core.repository.result.OpenTaskCounts;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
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
//@Testcontainers
//@DataJpaTest
//@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
//@ContextConfiguration(classes = JpaTestConfig.class)
//public class AssignmentRepositoryTest {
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
//    AssignmentRepository assignmentRepository;
//
//    @Test
//    void contextLoads() {
//        assertThat(assignmentRepository).isNotNull();
//    }
//
//    @Autowired
//    org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager em;
//
//
//    @Test
//    void findByLessonCourseId_returnsSortedAssignments() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//
//        var now = OffsetDateTime.now();
//        persistAssignment(lesson, "A2", now.plusDays(2));
//        persistAssignment(lesson, "A1", now.plusDays(1));
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Assignment> res = assignmentRepository.findByLesson_Course_Id(
//                course.getId(), Sort.by(Sort.Direction.ASC, "dueDate")
//        );
//
//        // Assert
//        assertThat(res).extracting(Assignment::getTitle).containsExactly("A1", "A2");
//    }
//
//    @Test
//    void findByLessonId_returnsSortedAssignments() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//
//        var now = OffsetDateTime.now();
//        persistAssignment(lesson, "A2", now.plusDays(2));
//        persistAssignment(lesson, "A1", now.plusDays(1));
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Assignment> res = assignmentRepository.findByLesson_Id(
//                lesson.getId(), Sort.by(Sort.Direction.ASC, "dueDate")
//        );
//
//        // Assert
//        assertThat(res).extracting(Assignment::getTitle).containsExactly("A1", "A2");
//    }
//
//    @Test
//    void findUpcomingByStudentId_returnsPagedUpcomingAssignmentsForEnrolledStudent() {
//        // Arrange
//        var student = persistUser(Role.STUDENT, "Student");
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        persistEnrollment(student, course, EnrollmentStatus.ACTIVE);
//
//        var lesson = persistLesson(course, "L1", 1);
//        var now = OffsetDateTime.now();
//
//        // >= now
//        persistAssignment(lesson, "A1", now.plusDays(1));
//        persistAssignment(lesson, "A2", now.plusDays(2));
//        // < now -> darf nicht kommen
//        persistAssignment(lesson, "Past", now.minusDays(1));
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Page<Assignment> page = assignmentRepository.findUpcomingByStudentId(
//                student.getId(),
//                now,
//                PageRequest.of(0, 1, Sort.by("dueDate").ascending())
//        );
//
//        // Assert
//        assertThat(page.getTotalElements()).isEqualTo(2);
//        assertThat(page.getContent()).hasSize(1);
//        assertThat(page.getContent().get(0).getTitle()).isEqualTo("A1");
//    }
//
//    @Test
//    void findCourseIdByAssignmentId_returnsCourseId() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var a = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Optional<Long> courseId = assignmentRepository.findCourseIdByAssignmentId(a.getId());
//
//        // Assert
//        assertThat(courseId).contains(course.getId());
//    }
//
//
//
//    @Test
//    void averagePointsForAssignment_ignoresNullPoints() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//        var a = persistAssignment(lesson, "A1", OffsetDateTime.now().plusDays(1));
//
//        var s1 = persistUser(Role.STUDENT, "S1");
//        var s2 = persistUser(Role.STUDENT, "S2");
//        persistSubmission(s1, a, 10);
//        persistSubmission(s2, a, null); // soll ignoriert werden
//
//        em.flush();
//        em.clear();
//
//        // Act
//        Double avg = assignmentRepository.averagePointsForAssignment(a.getId());
//
//        // Assert
//        assertThat(avg).isEqualTo(10.0);
//    }
//
//    @Test
//    void countOpenUpcomingAndOverdue_countsOnlyOpenAssignments_excludingSubmitted() {
//        // Arrange
//        var student = persistUser(Role.STUDENT, "Student");
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//
//        var now = OffsetDateTime.now();
//
//        // Open upcoming (2)
//        var up1 = persistAssignment(lesson, "Up1", now.plusDays(1));
//        var up2 = persistAssignment(lesson, "Up2", now.plusDays(2));
//
//        // Overdue open (1)
//        persistAssignment(lesson, "Over", now.minusDays(1));
//
//        // Submitted upcoming -> darf NICHT zählen
//        var submitted = persistAssignment(lesson, "Submitted", now.plusDays(3));
//        persistSubmission(student, submitted, null);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        OpenTaskCounts res =
//                assignmentRepository.countOpenUpcomingAndOverdue(student.getId(), List.of(course.getId()), now);
//
//        assertThat(res).isNotNull();
//        assertThat(res.getUpcoming()).isEqualTo(2L);
//        assertThat(res.getOverdue()).isEqualTo(1L);;
//    }
//
//    @Test
//    void findOwnedByInstructor_returnsAssignmentOnlyIfOwned() {
//        // Arrange
//        var instructor1 = persistUser(Role.INSTRUCTOR, "Inst1");
//        var instructor2 = persistUser(Role.INSTRUCTOR, "Inst2");
//
//        var course1 = persistCourse(instructor1, "C1");
//        var course2 = persistCourse(instructor2, "C2");
//
//        var lesson1 = persistLesson(course1, "L1", 1);
//        var lesson2 = persistLesson(course2, "L2", 1);
//
//        var a1 = persistAssignment(lesson1, "A1", OffsetDateTime.now().plusDays(1));
//        var a2 = persistAssignment(lesson2, "A2", OffsetDateTime.now().plusDays(1));
//
//        em.flush();
//        em.clear();
//
//        // Act + Assert
//        assertThat(assignmentRepository.findOwnedByInstructor(instructor1.getId(), a1.getId())).isPresent();
//        assertThat(assignmentRepository.findOwnedByInstructor(instructor1.getId(), a2.getId())).isEmpty();
//    }
//
//    @Test
//    void findUpcomingAssignmentsForStudent_returnsOnlyOpenFuture_sortedByDueDate() {
//        // Arrange
//        var student = persistUser(Role.STUDENT, "Student");
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        var lesson = persistLesson(course, "L1", 1);
//
//        var now = OffsetDateTime.now();
//
//        var a1 = persistAssignment(lesson, "A1", now.plusDays(1));
//        var a2 = persistAssignment(lesson, "A2", now.plusDays(2));
//        var overdue = persistAssignment(lesson, "Over", now.minusDays(1));
//
//        // submitted => excluded
//        persistSubmission(student, a2, null);
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Assignment> res = assignmentRepository.findUpcomingAssignmentsForStudent(
//                student.getId(),
//                List.of(course.getId()),
//                now
//        );
//
//        // Assert
//        assertThat(res).extracting(Assignment::getTitle).containsExactly("A1");
//        assertThat(res.get(0).getDueDate()).isAfter(now);
//    }
//
//    @Test
//    void countAssignmentsByCourseIds_countsCorrectly() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var c1 = persistCourse(instructor, "C1");
//        var c2 = persistCourse(instructor, "C2");
//
//        var l1 = persistLesson(c1, "L1", 1);
//        var l2 = persistLesson(c2, "L2", 1);
//
//        var now = OffsetDateTime.now();
//        persistAssignment(l1, "A1", now.plusDays(1));
//        persistAssignment(l1, "A2", now.plusDays(2));
//        persistAssignment(l2, "B1", now.plusDays(1));
//
//        em.flush();
//        em.clear();
//
//        // Act
//        List<Object[]> rows = assignmentRepository.countAssignmentsByCourseIds(List.of(c1.getId(), c2.getId()));
//
//        // Assert
//        Map<Long, Integer> counts = rows.stream().collect(Collectors.toMap(
//                r -> (Long) r[0],
//                r -> ((Number) r[1]).intValue()
//        ));
//
//        assertThat(counts.get(c1.getId())).isEqualTo(2);
//        assertThat(counts.get(c2.getId())).isEqualTo(1);
//    }
//
//    @Test
//    void countGroupedByLessonIdsList_andDefaultMap_countCorrectly() {
//        // Arrange
//        var instructor = persistUser(Role.INSTRUCTOR, "Inst");
//        var course = persistCourse(instructor, "C1");
//        var l1 = persistLesson(course, "L1", 1);
//        var l2 = persistLesson(course, "L2", 2);
//
//        var now = OffsetDateTime.now();
//        persistAssignment(l1, "A1", now.plusDays(1));
//        persistAssignment(l1, "A2", now.plusDays(2));
//        persistAssignment(l2, "B1", now.plusDays(1));
//
//        em.flush();
//        em.clear();
//
//        // Act (raw rows)
//        List<Object[]> rows =
//                assignmentRepository.countGroupedByLessonIdsList(List.of(l1.getId(), l2.getId()));
//
//        // Assert (rows -> Map<Long,Integer>)
//        Map<Long, Integer> countsFromRows = rows.stream().collect(Collectors.toMap(
//                r -> (Long) r[0],
//                r -> ((Number) r[1]).intValue()
//        ));
//
//        assertThat(countsFromRows.get(l1.getId())).isEqualTo(2);
//        assertThat(countsFromRows.get(l2.getId())).isEqualTo(1);
//
//        // Act (default mapper)
//        Map<Long, Integer> counts =
//                assignmentRepository.countGroupedByLessonIds(List.of(l1.getId(), l2.getId()));
//
//        // Assert
//        assertThat(counts.get(l1.getId())).isEqualTo(2);
//        assertThat(counts.get(l2.getId())).isEqualTo(1);
//    }
//
//    // ---------------- helpers ----------------
//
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
//    private Enrollment persistEnrollment(User student, Course course, EnrollmentStatus status) {
//        Enrollment e = new Enrollment();
//        e.setStudent(student);
//        e.setCourse(course);
//        e.setStatus(status);
//        e.setEnrolledAt(OffsetDateTime.now());
//        em.persist(e);
//        return e;
//    }
//
//    private Submission persistSubmission(User student, Assignment assignment, Integer pointsAwarded) {
//        Submission s = new Submission();
//        s.setStudent(student);
//        s.setAssignment(assignment);
//        s.setPointsAwarded(pointsAwarded);
//        s.setSubmittedAt(OffsetDateTime.now());
//        em.persist(s);
//        return s;
//    }
//
//
//
//}
