//package com.ba.api_optimized_rest.config;
//
//import jakarta.annotation.PostConstruct;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.time.Clock;
//
//@Configuration
//public class TimeConfig {
//
//    @Bean
//    public Clock clock() {
//        return Clock.systemUTC();
//    }
//
//    @PostConstruct
//    public void test() {
//        System.out.println(">>> TimeConfig LOADED");
//    }
//}
