package com.ba.api_standard.monitoring;

import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class HibernateInspectorConfig {

    @Bean
    HibernatePropertiesCustomizer statementInspectorCustomizer(SqlCountInspector inspector) {
        return (Map<String, Object> props) ->
                props.put("hibernate.session_factory.statement_inspector", inspector);
    }
}