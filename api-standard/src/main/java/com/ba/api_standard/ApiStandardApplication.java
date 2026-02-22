package com.ba.api_standard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.ba.api_standard", "com.ba.core"})
@EnableJpaRepositories(basePackages = {"com.ba.api_standard.persistence.jpa", "com.ba.core.repository.jpa"})
@ConfigurationPropertiesScan
@EntityScan(basePackages = "com.ba.core.model")
public class ApiStandardApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiStandardApplication.class, args);
    }
}
