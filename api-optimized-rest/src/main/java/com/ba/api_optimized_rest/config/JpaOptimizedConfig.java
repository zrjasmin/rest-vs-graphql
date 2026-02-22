package com.ba.api_optimized_rest.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@Profile("optimized")
@EnableJpaRepositories(basePackages = "com.ba.api_optimized.peristence.optimized")
public class JpaOptimizedConfig {
}
