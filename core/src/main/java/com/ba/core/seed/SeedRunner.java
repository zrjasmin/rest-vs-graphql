package com.ba.core.seed;

import com.ba.core.repository.jpa.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Component
@Profile("seed") // nur wenn seed-Profil aktiv ist
public class SeedRunner implements CommandLineRunner {

    private final JdbcTemplate jdbc;
    private final SeedProperties props;

    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final AssignmentRepository assignmentRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final SubmissionRepository submissionRepo;

    public SeedRunner(
            JdbcTemplate jdbc,
            SeedProperties props,
            UserRepository userRepo,
            CourseRepository courseRepo,
            LessonRepository lessonRepo,
            AssignmentRepository assignmentRepo,
            EnrollmentRepository enrollmentRepo,
            SubmissionRepository submissionRepo
    ) {
        this.jdbc = jdbc;
        this.props = props;
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.lessonRepo = lessonRepo;
        this.assignmentRepo = assignmentRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.submissionRepo = submissionRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!props.enabled()) return;

        Integer exists = jdbc.queryForObject("""
        select count(*)
        from information_schema.tables
        where table_schema='public' and table_name='app_user'
    """, Integer.class);

        if (exists != null && exists > 0) {
            jdbc.execute("""
            TRUNCATE TABLE submission, enrollment, assignment, lesson, course, app_user
            RESTART IDENTITY CASCADE
        """);
        }

        SeedPlan plan = switch (props.size()) {
            case "small" -> SeedPlans.small(props.seed());
            case "medium" -> SeedPlans.medium(props.seed());
            default -> throw new IllegalArgumentException("Unknown seed size: " + props.size());
        };

        SeedData data = new SeedGenerator().generate(plan, Clock.systemUTC());

        userRepo.saveAll(data.users());
        courseRepo.saveAll(data.courses());
        lessonRepo.saveAll(data.lessons());
        assignmentRepo.saveAll(data.assignments());
        enrollmentRepo.saveAll(data.enrollments());
        submissionRepo.saveAll(data.submissions());


        // Sichtbarer Beweis fürs Messen:
        System.out.printf(
                "Seed done (%s/%d): users=%d courses=%d lessons=%d assignments=%d enrollments=%d submissions=%d%n",
                plan.name(), plan.randomSeed(),
                userRepo.count(), courseRepo.count(), lessonRepo.count(),
                assignmentRepo.count(), enrollmentRepo.count(), submissionRepo.count()
        );
    }
}
