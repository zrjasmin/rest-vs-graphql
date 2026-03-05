//package com.ba.core.monitoring;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//@Configuration
//public class WebMvcMetricsConfig implements WebMvcConfigurer {
//
//    private final SqlCountInterceptor interceptor;
//
//    public WebMvcMetricsConfig(SqlCountInterceptor interceptor) {
//        this.interceptor = interceptor;
//    }
//
//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        System.out.println("WebMvcMetricsConfig loaded");
//        registry.addInterceptor(interceptor)
//                .addPathPatterns("/api/**");
//    }
//}