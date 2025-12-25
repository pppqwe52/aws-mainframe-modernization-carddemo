# Spring Boot Actuator Endpoints

This document describes the Spring Boot Actuator endpoints exposed by the CardDemo Backend service for monitoring and observability.

## Overview

Spring Boot Actuator provides production-ready features to help monitor and manage the application. The CardDemo Backend exposes several actuator endpoints for health checks, metrics, and application information.

## Exposed Endpoints

### Health Endpoint

**URL:** `/api/actuator/health`

**Purpose:** Provides health status of the application and its components

**Access:** Public (no authentication required)

**Response Example:**
```json
{
  "status": "UP",
  "components": {
    "application": {
      "status": "UP",
      "details": {
        "application": "CardDemo Backend",
        "status": "Healthy",
        "memory": "15.23% used (623 MB / 4096 MB)",
        "uptime": "2 hours, 15 minutes",
        "threads": 25
      }
    },
    "database": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "status": "Connection successful"
      }
    },
    "redis": {
      "status": "UP",
      "details": {
        "cache": "Redis",
        "status": "Connection successful",
        "response": "PONG"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 500000000000,
        "free": 250000000000,
        "threshold": 10485760
      }
    }
  }
}
```

### Liveness Probe

**URL:** `/api/actuator/health/liveness`

**Purpose:** Kubernetes liveness probe - indicates if the application is running

**Access:** Public (no authentication required)

**Response Example:**
```json
{
  "status": "UP"
}
```

### Readiness Probe

**URL:** `/api/actuator/health/readiness`

**Purpose:** Kubernetes readiness probe - indicates if the application is ready to accept traffic

**Access:** Public (no authentication required)

**Response Example:**
```json
{
  "status": "UP"
}
```

### Info Endpoint

**URL:** `/api/actuator/info`

**Purpose:** Provides application information including version, build details, and environment

**Access:** Public (no authentication required)

**Response Example:**
```json
{
  "application": {
    "name": "CardDemo Backend",
    "description": "CardDemo Modernization - Backend Service",
    "version": "1.0.0",
    "timestamp": "2025-12-25T19:00:00"
  },
  "build": {
    "java-version": "17.0.9",
    "spring-boot-version": "3.2.1"
  }
}
```

### Metrics Endpoint

**URL:** `/api/actuator/metrics`

**Purpose:** Lists all available metrics

**Access:** Public (no authentication required)

**Response Example:**
```json
{
  "names": [
    "jvm.memory.used",
    "jvm.memory.max",
    "jvm.threads.live",
    "http.server.requests",
    "system.cpu.usage",
    "process.uptime",
    "hikaricp.connections.active",
    "cache.gets",
    "cache.puts"
  ]
}
```

**Specific Metric URL:** `/api/actuator/metrics/{metric-name}`

Example: `/api/actuator/metrics/jvm.memory.used`

```json
{
  "name": "jvm.memory.used",
  "description": "The amount of used memory",
  "baseUnit": "bytes",
  "measurements": [
    {
      "statistic": "VALUE",
      "value": 653426688
    }
  ],
  "availableTags": [
    {
      "tag": "area",
      "values": ["heap", "nonheap"]
    }
  ]
}
```

### Prometheus Endpoint

**URL:** `/api/actuator/prometheus`

**Purpose:** Exposes metrics in Prometheus format for scraping

**Access:** Public (no authentication required)

**Content-Type:** `text/plain;version=0.0.4;charset=utf-8`

**Response Example:**
```
# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",id="G1 Eden Space",} 1.048576E8
jvm_memory_used_bytes{area="heap",id="G1 Old Gen",} 5.24288E8
# HELP http_server_requests_seconds  
# TYPE http_server_requests_seconds summary
http_server_requests_seconds_count{exception="None",method="GET",outcome="SUCCESS",status="200",uri="/api/accounts",} 150.0
http_server_requests_seconds_sum{exception="None",method="GET",outcome="SUCCESS",status="200",uri="/api/accounts",} 2.5
```

## Custom Health Indicators

The CardDemo Backend includes three custom health indicators:

### 1. DatabaseHealthIndicator

- **Component Name:** `database`
- **Purpose:** Checks PostgreSQL database connectivity
- **Check Method:** Executes `SELECT 1` query
- **Status:** UP if query succeeds, DOWN otherwise

### 2. RedisHealthIndicator

- **Component Name:** `redis`
- **Purpose:** Checks Redis cache connectivity
- **Check Method:** Executes `PING` command
- **Status:** UP if receives "PONG", DOWN otherwise
- **Configuration:** Can be disabled with `management.health.redis.enabled=false`

### 3. ApplicationHealthIndicator

- **Component Name:** `application`
- **Purpose:** Monitors JVM health and application status
- **Checks:**
  - Memory usage (triggers DOWN if > 90%)
  - Application uptime
  - Thread count
- **Status:** UP if memory usage < 90%, DOWN otherwise

## Configuration

### Development Environment

In `application-dev.yml`:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: "*"  # Expose all endpoints
  endpoint:
    health:
      show-details: always  # Show full health details
```

### Production Environment

In `application-prod.yml`:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus  # Only expose necessary endpoints
  endpoint:
    health:
      show-details: never  # Hide sensitive details
```

## Security Configuration

Actuator endpoints are configured in `SecurityConfig.java` to allow public access:

```java
.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
.requestMatchers(HttpMethod.GET, "/actuator/health/**").permitAll()
.requestMatchers(HttpMethod.GET, "/actuator/info").permitAll()
.requestMatchers(HttpMethod.GET, "/actuator/metrics").permitAll()
.requestMatchers(HttpMethod.GET, "/actuator/metrics/**").permitAll()
.requestMatchers(HttpMethod.GET, "/actuator/prometheus").permitAll()
```

## Container Health Checks

### Docker Health Check

In `Dockerfile`:
```dockerfile
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/api/actuator/health || exit 1
```

### Kubernetes Probes

In Kubernetes deployment:
```yaml
livenessProbe:
  httpGet:
    path: /api/actuator/health/liveness
    port: 8080
  initialDelaySeconds: 30
  periodSeconds: 10
  timeoutSeconds: 3
  failureThreshold: 3

readinessProbe:
  httpGet:
    path: /api/actuator/health/readiness
    port: 8080
  initialDelaySeconds: 20
  periodSeconds: 5
  timeoutSeconds: 3
  failureThreshold: 3
```

## Prometheus Integration

### Prometheus Configuration

Add the following to `prometheus.yml`:
```yaml
scrape_configs:
  - job_name: 'carddemo-backend'
    metrics_path: '/api/actuator/prometheus'
    static_configs:
      - targets: ['backend:8080']
    scrape_interval: 15s
```

### Available Metrics

- **JVM Metrics:** Memory, threads, GC, class loading
- **HTTP Metrics:** Request count, duration, status codes
- **Database Metrics:** Connection pool size, active connections
- **Cache Metrics:** Hit rate, miss rate, evictions
- **Custom Metrics:** Business-specific metrics

## Testing

Run actuator endpoint tests:
```bash
mvn test -Dtest=ActuatorEndpointsTest
```

## Requirements

This implementation satisfies the following requirements:

- **Requirement 7.1:** Expose health endpoint for container health checks
- **Requirement 7.3:** Expose metrics endpoint for Prometheus

## References

- [Spring Boot Actuator Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Micrometer Documentation](https://micrometer.io/docs)
- [Prometheus Documentation](https://prometheus.io/docs/introduction/overview/)
