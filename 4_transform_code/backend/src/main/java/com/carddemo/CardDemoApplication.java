package com.carddemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * CardDemo Backend Application
 * 
 * Main application class for the CardDemo modernization project.
 * This application provides REST API services for the CardDemo system,
 * replacing the legacy COBOL/CICS mainframe application.
 * 
 * Key Features:
 * - User authentication and authorization (JWT-based)
 * - Menu management with role-based access control
 * - PostgreSQL database integration
 * - Spring Security for API protection
 * - OpenAPI documentation
 * - Actuator endpoints for monitoring
 * 
 * @author CardDemo Team
 * @version 1.0.0
 * @since 2025-12-14
 */
@SpringBootApplication
@EnableJpaAuditing
public class CardDemoApplication {

    /**
     * Main entry point for the Spring Boot application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(CardDemoApplication.class, args);
    }
}
