package com.carddemo.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

/**
 * Actuator Configuration
 * 
 * Configures Spring Boot Actuator endpoints for monitoring and observability
 * 
 * Exposed endpoints:
 * - /actuator/health - Health check endpoint for container orchestration
 * - /actuator/health/liveness - Kubernetes liveness probe
 * - /actuator/health/readiness - Kubernetes readiness probe
 * - /actuator/info - Application information
 * - /actuator/metrics - Micrometer metrics
 * - /actuator/prometheus - Prometheus metrics endpoint
 * 
 * Custom health indicators:
 * - DatabaseHealthIndicator - PostgreSQL connection health
 * - RedisHealthIndicator - Redis cache connection health
 * - ApplicationHealthIndicator - JVM memory and application status
 * 
 * Configuration is primarily done through application.yml:
 * - management.endpoints.web.exposure.include: health,info,metrics,prometheus
 * - management.endpoint.health.show-details: when-authorized (prod) / always (dev)
 * - management.endpoint.health.probes.enabled: true (for K8s liveness/readiness)
 * - management.metrics.export.prometheus.enabled: true
 * 
 * Security configuration for actuator endpoints is handled in SecurityConfig.java
 * 
 * Requirements: 7.1, 7.3
 */
@Slf4j
@Configuration
public class ActuatorConfig {
    
    public ActuatorConfig() {
        log.info("Actuator configuration initialized");
        log.info("Health endpoint: /actuator/health");
        log.info("Liveness probe: /actuator/health/liveness");
        log.info("Readiness probe: /actuator/health/readiness");
        log.info("Info endpoint: /actuator/info");
        log.info("Metrics endpoint: /actuator/metrics");
        log.info("Prometheus endpoint: /actuator/prometheus");
    }
}
