package com.factory.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application entry point for factory monitoring.
 * Starts embedded server, JDBC datasource, and all API components.
 */
@SpringBootApplication
public class FactoryMonitorApplication {
    public static void main(String[] args) {
        SpringApplication.run(FactoryMonitorApplication.class, args);
    }
}
