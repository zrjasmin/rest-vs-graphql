package com.ba.api_standard.monitoring;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcMetricsConfig implements WebMvcConfigurer {

    private final SqlCountInterceptor interceptor;

    public WebMvcMetricsConfig(SqlCountInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor)
                .addPathPatterns("/api/**", "/graphql");
    }
}