package com.auction.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing
public class MongoConfig {
    // MongoDB configuration handled by Spring Boot auto-configuration
    // Additional custom configurations can be added here if needed
}
