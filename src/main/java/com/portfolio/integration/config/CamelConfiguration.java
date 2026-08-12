package com.portfolio.integration.config;

import org.apache.camel.processor.idempotent.jdbc.JdbcMessageIdRepository;
import org.apache.camel.spi.IdempotentRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class CamelConfiguration {
    @Bean
    IdempotentRepository idempotentRepository(DataSource dataSource) {
        return new JdbcMessageIdRepository(dataSource, "partner-dispatch");
    }
}
