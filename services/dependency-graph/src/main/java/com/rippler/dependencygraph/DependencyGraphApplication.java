package com.rippler.dependencygraph;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for the Dependency Graph Service.
 * This service builds and maintains an in-memory service dependency graph
 * for automated impact analysis.
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
public class DependencyGraphApplication {

    public static void main(String[] args) {
        SpringApplication.run(DependencyGraphApplication.class, args);
    }
}
