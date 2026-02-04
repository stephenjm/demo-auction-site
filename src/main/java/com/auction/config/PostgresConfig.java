package com.auction.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class PostgresConfig {
    // PostgreSQL configuration handled by Spring Boot auto-configuration
    // Additional custom configurations can be added here if needed
}
