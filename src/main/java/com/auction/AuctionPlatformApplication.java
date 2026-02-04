package com.auction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories(basePackages = "com.auction.repository.mongodb")
@EnableJpaRepositories(basePackages = "com.auction.repository.postgres")
public class AuctionPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuctionPlatformApplication.class, args);
    }
}
