package com.ba.api_standard.seed;

import com.ba.api_standard.persistence.jpa.*;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "app.seed.size=medium",
        "app.seed.seed=42",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create"
})
@ActiveProfiles("seed")
class SeedRunnerIT {

    @Autowired
    com.ba.core.seed.SeedRunner seedRunner;

    @Autowired
    UserRepository userRepo;
    @Autowired
    CourseRepository courseRepo;
    @Autowired
    SubmissionQueryJpaRepository submissionRepo;

    @Test
    void seedsExpectedCounts() throws Exception {
        seedRunner.run();

        assertEquals(155, userRepo.count());
        assertEquals(30, courseRepo.count());
        assertEquals(60000, submissionRepo.count());
    }
}

