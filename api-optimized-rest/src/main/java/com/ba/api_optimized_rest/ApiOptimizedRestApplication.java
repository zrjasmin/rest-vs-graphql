package com.ba.api_optimized_rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.time.Clock;

@SpringBootApplication(scanBasePackages = {"com.ba.api_optimized_rest", "com.ba.core"})
@EnableJpaRepositories(basePackages =  "com.ba.core.repository.jpa")
@ConfigurationPropertiesScan
@EntityScan(basePackages = "com.ba.core.model")
public class ApiOptimizedRestApplication {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }


    public static void main(String[] args) {
        SpringApplication.run(ApiOptimizedRestApplication.class, args);
    }


}

