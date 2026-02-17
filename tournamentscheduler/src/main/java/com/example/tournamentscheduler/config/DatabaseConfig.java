package com.example.tournamentscheduler.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
public class DatabaseConfig {

    @Bean
    CommandLineRunner checkConnection(MongoTemplate mongoTemplate) {
        return args -> {
            try {
                // This tries to list collection names to test the connection
                mongoTemplate.getCollectionNames();
                System.out.println("✅ MongoDB Connected Successfully!");
            } catch (Exception e) {
                System.err.println("❌ MongoDB Connection Failed: " + e.getMessage());
            }
        };
    }
}