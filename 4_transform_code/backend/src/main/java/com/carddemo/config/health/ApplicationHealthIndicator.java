package com.carddemo.config.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;

/**
 * Custom Application Health Indicator
 * 
 * Provides overall application health status including:
 * - JVM memory usage
 * - Application uptime
 * - Thread count
 * 
 * Requirements: 7.1
 */
@Slf4j
@Component
public class ApplicationHealthIndicator implements HealthIndicator {

    private static final double MEMORY_THRESHOLD = 0.9; // 90% memory usage threshold

    @Override
    public Health health() {
        try {
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            MemoryUsage heapMemory = memoryBean.getHeapMemoryUsage();
            
            long used = heapMemory.getUsed();
            long max = heapMemory.getMax();
            double usageRatio = (double) used / max;
            
            long uptimeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
            int threadCount = ManagementFactory.getThreadMXBean().getThreadCount();
            
            Health.Builder healthBuilder = usageRatio < MEMORY_THRESHOLD 
                    ? Health.up() 
                    : Health.down();
            
            return healthBuilder
                    .withDetail("application", "CardDemo Backend")
                    .withDetail("status", usageRatio < MEMORY_THRESHOLD ? "Healthy" : "High memory usage")
                    .withDetail("memory", String.format("%.2f%% used (%d MB / %d MB)", 
                            usageRatio * 100, 
                            used / (1024 * 1024), 
                            max / (1024 * 1024)))
                    .withDetail("uptime", formatUptime(uptimeMillis))
                    .withDetail("threads", threadCount)
                    .build();
        } catch (Exception e) {
            log.error("Application health check failed", e);
            return Health.down()
                    .withDetail("application", "CardDemo Backend")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
    
    private String formatUptime(long uptimeMillis) {
        long seconds = uptimeMillis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return String.format("%d days, %d hours", days, hours % 24);
        } else if (hours > 0) {
            return String.format("%d hours, %d minutes", hours, minutes % 60);
        } else if (minutes > 0) {
            return String.format("%d minutes, %d seconds", minutes, seconds % 60);
        } else {
            return String.format("%d seconds", seconds);
        }
    }
}
