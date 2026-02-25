package com.ba.api_standard.seed;

import com.ba.api_standard.persistence.jpa.*;
import com.ba.core.repository.jpa.CourseRepository;
import com.ba.core.repository.jpa.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
@Testcontainers
@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "app.seed.size=medium",
        "app.seed.seed=42",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create"
})
@ActiveProfiles("seed")
class SeedRunnerIT {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15")
                    .withDatabaseName("test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void dsProps(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @Autowired com.ba.core.seed.SeedRunner seedRunner;
    @Autowired com.ba.core.repository.jpa.UserRepository userRepo;
    @Autowired com.ba.core.repository.jpa.CourseRepository courseRepo;
    @Autowired com.ba.api_standard.persistence.jpa.SubmissionQueryJpaRepository submissionRepo;

    @Test
    void seedsExpectedCounts() throws Exception {
        seedRunner.run();
        // asserts...
    }
}